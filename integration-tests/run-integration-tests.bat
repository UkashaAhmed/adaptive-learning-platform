@echo off
setlocal enabledelayedexpansion

REM Integration Test Runner for Adaptive Learning Platform (Windows)
REM This script sets up the test environment and runs integration tests

echo 🚀 Starting Adaptive Learning Platform Integration Tests

REM Check if Docker is running
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker is not running. Please start Docker and try again.
    exit /b 1
)

REM Check if Docker Compose is available
docker-compose --version >nul 2>&1
if errorlevel 1 (
    echo [ERROR] docker-compose is not installed. Please install it and try again.
    exit /b 1
)

echo [INFO] Starting test infrastructure...
cd ..
docker-compose -f docker-compose.test.yml up -d

echo [INFO] Waiting for services to be ready...
timeout /t 30 /nobreak >nul

echo [INFO] Running integration tests...
cd integration-tests

REM Set test environment variables
set SPRING_PROFILES_ACTIVE=integration-test
set SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/adaptive_learning_test
set SPRING_DATASOURCE_USERNAME=test
set SPRING_DATASOURCE_PASSWORD=test
set SPRING_DATA_MONGODB_URI=mongodb://localhost:27018/adaptive_learning_content_test
set SPRING_KAFKA_BOOTSTRAP_SERVERS=localhost:9093
set SPRING_REDIS_HOST=localhost
set SPRING_REDIS_PORT=6380
set INFLUXDB_URL=http://localhost:8087
set INFLUXDB_TOKEN=test-token
set INFLUXDB_ORG=adaptive-learning-test
set INFLUXDB_BUCKET=behavioral-metrics-test

REM Run the tests
mvn test -Dspring.profiles.active=integration-test
set test_result=!errorlevel!

REM Cleanup
echo [INFO] Cleaning up test environment...
cd ..
docker-compose -f docker-compose.test.yml down -v --remove-orphans

if !test_result! equ 0 (
    echo [SUCCESS] All integration tests passed! ✅
) else (
    echo [ERROR] Some integration tests failed! ❌
)

echo [INFO] Test reports available in: integration-tests/target/surefire-reports/

exit /b !test_result!