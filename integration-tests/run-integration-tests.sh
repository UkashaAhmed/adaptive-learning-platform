#!/bin/bash

# Integration Test Runner for Adaptive Learning Platform
# This script sets up the test environment and runs integration tests

set -e

echo "🚀 Starting Adaptive Learning Platform Integration Tests"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Function to print colored output
print_status() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

print_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

print_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

print_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    print_error "Docker is not running. Please start Docker and try again."
    exit 1
fi

# Check if Docker Compose is available
if ! command -v docker-compose &> /dev/null; then
    print_error "docker-compose is not installed. Please install it and try again."
    exit 1
fi

# Function to wait for service to be ready
wait_for_service() {
    local service_name=$1
    local port=$2
    local max_attempts=30
    local attempt=1

    print_status "Waiting for $service_name to be ready on port $port..."
    
    while [ $attempt -le $max_attempts ]; do
        if nc -z localhost $port 2>/dev/null; then
            print_success "$service_name is ready!"
            return 0
        fi
        
        echo -n "."
        sleep 2
        attempt=$((attempt + 1))
    done
    
    print_error "$service_name failed to start within expected time"
    return 1
}

# Function to cleanup
cleanup() {
    print_status "Cleaning up test environment..."
    docker-compose -f ../docker-compose.test.yml down -v --remove-orphans 2>/dev/null || true
    print_success "Cleanup completed"
}

# Set trap to cleanup on exit
trap cleanup EXIT

# Step 1: Start test infrastructure
print_status "Starting test infrastructure..."
cd ..
docker-compose -f docker-compose.test.yml up -d

# Step 2: Wait for services to be ready
wait_for_service "PostgreSQL" 5433
wait_for_service "MongoDB" 27018
wait_for_service "Redis" 6380
wait_for_service "InfluxDB" 8087
wait_for_service "Kafka" 9093

# Give services a bit more time to fully initialize
print_status "Allowing services to fully initialize..."
sleep 10

# Step 3: Run integration tests
print_status "Running integration tests..."
cd integration-tests

# Set test environment variables
export SPRING_PROFILES_ACTIVE=integration-test
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/adaptive_learning_test
export SPRING_DATASOURCE_USERNAME=test
export SPRING_DATASOURCE_PASSWORD=test
export SPRING_DATA_MONGODB_URI=mongodb://localhost:27018/adaptive_learning_content_test
export SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9093
export SPRING_REDIS_HOST=localhost
export SPRING_REDIS_PORT=6380
export INFLUXDB_URL=http://localhost:8087
export INFLUXDB_TOKEN=test-token
export INFLUXDB_ORG=adaptive-learning-test
export INFLUXDB_BUCKET=behavioral-metrics-test

# Run the tests
if mvn test -Dspring.profiles.active=integration-test; then
    print_success "All integration tests passed! ✅"
    exit_code=0
else
    print_error "Some integration tests failed! ❌"
    exit_code=1
fi

# Step 4: Generate test report
print_status "Generating test report..."
if [ -d "target/surefire-reports" ]; then
    print_status "Test reports available in: integration-tests/target/surefire-reports/"
    
    # Count test results
    total_tests=$(find target/surefire-reports -name "*.xml" -exec grep -l "testcase" {} \; | wc -l)
    if [ $total_tests -gt 0 ]; then
        print_success "Generated reports for $total_tests test classes"
    fi
fi

# Step 5: Show summary
print_status "Integration Test Summary:"
echo "=========================="
echo "Test Infrastructure: ✅ Started successfully"
echo "Database Connections: ✅ PostgreSQL, MongoDB, Redis, InfluxDB"
echo "Message Queue: ✅ Kafka"
echo "Test Execution: $([ $exit_code -eq 0 ] && echo "✅ PASSED" || echo "❌ FAILED")"
echo "=========================="

exit $exit_code