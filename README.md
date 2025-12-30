# Adaptive Learning Platform

An adaptive learning platform designed specifically for neurodivergent children aged 5-14, providing personalized educational experiences that adjust in real-time based on individual learning patterns, attention spans, and sensory needs.

## Architecture

The platform uses a microservices architecture with:

- **Frontend**: React TypeScript with accessibility-focused design
- **Backend Services**: Java Spring Boot microservices
- **AI Services**: Python FastAPI for behavioral analysis
- **Databases**: PostgreSQL, MongoDB, Redis, InfluxDB
- **Message Queue**: Apache Kafka
- **API Gateway**: Spring Cloud Gateway

## Quick Start

### Prerequisites

- Java 17+
- Node.js 18+
- Python 3.11+
- Docker and Docker Compose
- Maven 3.8+

### Development Setup

1. **Start infrastructure services:**
   ```bash
   docker-compose up -d postgres mongodb redis influxdb kafka zookeeper
   ```

2. **Start AI services:**
   ```bash
   cd ai-services
   pip install -r requirements.txt
   python main.py
   ```

3. **Start Java services:**
   ```bash
   # API Gateway
   cd api-gateway
   mvn spring-boot:run

   # User Management Service
   cd user-management-service
   mvn spring-boot:run

   # Learning Content Service
   cd learning-content-service
   mvn spring-boot:run

   # Progress Tracking Service
   cd progress-tracking-service
   mvn spring-boot:run
   ```

4. **Start Frontend:**
   ```bash
   cd frontend
   npm install
   npm start
   ```

### Service Ports

- Frontend: http://localhost:3000
- API Gateway: http://localhost:8080
- User Management: http://localhost:8081
- Learning Content: http://localhost:8082
- Progress Tracking: http://localhost:8083
- AI Services: http://localhost:8000

### Database Connections

- PostgreSQL: localhost:5432 (postgres/postgres)
- MongoDB: localhost:27017 (admin/password)
- Redis: localhost:6379
- InfluxDB: localhost:8086 (admin/password)
- Kafka: localhost:9092

## Development

### Running Tests

```bash
# Java services
mvn test

# Frontend
cd frontend
npm test

# AI services
cd ai-services
pytest
```

### Building

```bash
# All Java services
mvn clean package

# Frontend
cd frontend
npm run build

# AI services Docker image
docker build -t adaptive-learning-ai ./ai-services
```

## Accessibility Features

The platform is designed with accessibility as a core requirement:

- WCAG 2.1 AA compliance
- Screen reader support with ARIA labels
- Keyboard navigation
- High contrast mode support
- Reduced motion support
- Focus management
- Touch target sizing (44px minimum)

## Privacy & Security

- COPPA and FERPA compliant
- End-to-end encryption for sensitive data
- Role-based access control
- Data anonymization for exports
- Audit logging

## Contributing

Please read our contributing guidelines and ensure all tests pass before submitting pull requests.

## License

This project is licensed under the MIT License - see the LICENSE file for details.