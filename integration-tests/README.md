# Integration Tests

This module contains end-to-end integration tests for the Adaptive Learning Platform. These tests validate complete user learning journeys, cross-service communication, and real-time behavioral adaptation flows.

## Test Coverage

The integration tests cover the following requirements:
- **Requirements 1.1, 1.2, 1.3, 1.4**: Behavioral adaptation and learning personalization
- **Requirement 2.2**: Sensory overload detection and response

## Test Categories

### 1. User Learning Journey Tests (`UserLearningJourneyIntegrationTest`)
- Complete ADHD child learning journey with behavioral adaptation
- Autistic child learning journey with sensory overload response
- Cross-service communication during learning sessions

### 2. Behavioral Adaptation Flow Tests (`BehavioralAdaptationFlowIntegrationTest`)
- Real-time distraction detection and micro-game adaptation
- Sustained focus detection and difficulty scaling
- Frustration detection and task simplification
- Sensory overload detection and calming response
- Multi-pattern behavioral adaptation flows

### 3. Cross-Service Communication Tests (`CrossServiceCommunicationIntegrationTest`)
- User Management to Learning Content Service communication
- Learning Content to AI Services communication via Kafka
- Progress Tracking to all services communication
- API Gateway routing and service discovery
- End-to-end data flow across all services

## Test Infrastructure

The integration tests use TestContainers to spin up the following services:
- **PostgreSQL**: User data and behavioral events
- **MongoDB**: Learning content and modules
- **Redis**: Session caching
- **InfluxDB**: Time-series behavioral metrics
- **Kafka**: Real-time event streaming

## Running the Tests

### Prerequisites
- Docker and Docker Compose installed
- Java 17+
- Maven 3.6+

### Option 1: Using the Test Runner Script

**Linux/Mac:**
```bash
cd integration-tests
./run-integration-tests.sh
```

**Windows:**
```cmd
cd integration-tests
run-integration-tests.bat
```

### Option 2: Using Maven Directly

1. Start test infrastructure:
```bash
docker-compose -f docker-compose.test.yml up -d
```

2. Wait for services to be ready (about 30 seconds)

3. Run tests:
```bash
cd integration-tests
mvn test -Dspring.profiles.active=integration-test
```

4. Cleanup:
```bash
docker-compose -f docker-compose.test.yml down -v
```

### Option 3: Using Make

```bash
make test-integration
```

## Test Configuration

The tests use the `application-integration-test.yml` configuration file which:
- Configures TestContainers database connections
- Sets up Kafka topics for behavioral events
- Defines service endpoints for cross-service communication
- Configures behavioral adaptation thresholds for testing

## Test Data Flow

The integration tests simulate the following data flow:

1. **User Profile Creation** (User Management Service)
   - Child profile with neurodivergence characteristics
   - Sensory profile configuration

2. **Learning Session Start** (Learning Content Service)
   - Personalized content request based on profile
   - Session initialization

3. **Behavioral Event Generation** (Learning Content Service → Kafka)
   - User interactions (clicks, pauses, correct/incorrect answers)
   - Real-time event streaming

4. **AI Processing** (AI Services)
   - Behavioral pattern recognition
   - Adaptation recommendation generation

5. **Content Adaptation** (Learning Content Service)
   - Real-time difficulty adjustment
   - Sensory adaptation application

6. **Progress Tracking** (Progress Tracking Service)
   - Learning progress aggregation
   - Behavioral pattern analysis
   - Report generation

## Mock vs Real Services

The current implementation uses mock API calls for service interactions to focus on testing the integration patterns and data flows. In a full integration test setup, these would be replaced with actual HTTP calls to running services.

To convert to full integration tests:
1. Start all microservices (User Management, Learning Content, Progress Tracking, AI Services)
2. Replace mock methods with actual WebClient HTTP calls
3. Configure service discovery or direct service URLs

## Test Reports

Test reports are generated in `target/surefire-reports/` and include:
- Test execution results
- Timing information
- Failure details and stack traces
- TestContainers logs

## Troubleshooting

### Common Issues

1. **Docker not running**: Ensure Docker Desktop is started
2. **Port conflicts**: Check if ports 5433, 27018, 6380, 8087, 9093 are available
3. **Timeout issues**: Increase wait times in test configuration if services are slow to start
4. **Memory issues**: Ensure Docker has sufficient memory allocated (recommended: 4GB+)

### Debug Mode

To run tests with debug logging:
```bash
mvn test -Dspring.profiles.active=integration-test -Dlogging.level.com.adaptivelearning=DEBUG
```

### TestContainers Logs

TestContainers logs are available in the test output. To see more detailed container logs:
```bash
mvn test -Dspring.profiles.active=integration-test -Dtestcontainers.reuse.enable=true
```

## Future Enhancements

1. **Performance Testing**: Add load testing for concurrent users
2. **Chaos Engineering**: Test system resilience with service failures
3. **Security Testing**: Validate authentication and authorization flows
4. **Mobile Integration**: Test React Native mobile app integration
5. **Real AI Models**: Integration with actual machine learning models