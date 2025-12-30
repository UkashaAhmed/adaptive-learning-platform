# Adaptive Learning Platform - Deployment Guide

This guide covers the deployment, monitoring, and maintenance of the Adaptive Learning Platform.

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Local Development Setup](#local-development-setup)
3. [Production Deployment](#production-deployment)
4. [Monitoring and Observability](#monitoring-and-observability)
5. [Performance Monitoring](#performance-monitoring)
6. [Backup and Recovery](#backup-and-recovery)
7. [Troubleshooting](#troubleshooting)

## Prerequisites

### System Requirements

- **Docker**: 20.10+ with Docker Compose v2
- **Java**: OpenJDK 17+
- **Node.js**: 18+
- **Python**: 3.11+
- **Memory**: Minimum 8GB RAM (16GB recommended for production)
- **Storage**: Minimum 50GB free space
- **Network**: Ports 3000, 8000, 8080-8083, 5432, 27017, 6379, 8086, 9090-9093

### Development Tools

```bash
# Install required tools
make install

# Or manually:
mvn --version  # Maven 3.8+
npm --version  # npm 8+
pip --version  # pip 22+
```

## Local Development Setup

### Quick Start

```bash
# Clone the repository
git clone <repository-url>
cd adaptive-learning-platform

# Start infrastructure services
make start-infra

# Wait for services to be ready (30-60 seconds)
make health-check

# Start all application services
make start

# Access the application
open http://localhost:3000
```

### Step-by-Step Setup

1. **Start Infrastructure Services**
   ```bash
   make start-infra
   ```
   This starts PostgreSQL, MongoDB, Redis, InfluxDB, and Kafka.

2. **Build and Start Backend Services**
   ```bash
   make start-backend
   ```
   This starts the Java Spring Boot services on ports 8080-8083.

3. **Start AI Services**
   ```bash
   make start-ai
   ```
   This starts the Python FastAPI service on port 8000.

4. **Start Frontend**
   ```bash
   make start-frontend
   ```
   This starts the React development server on port 3000.

5. **Start Monitoring (Optional)**
   ```bash
   make start-monitoring
   ```
   This starts Prometheus, Grafana, and ELK stack.

### Service URLs

- **Frontend**: http://localhost:3000
- **API Gateway**: http://localhost:8080
- **User Management**: http://localhost:8081
- **Learning Content**: http://localhost:8082
- **Progress Tracking**: http://localhost:8083
- **AI Services**: http://localhost:8000
- **Prometheus**: http://localhost:9090
- **Grafana**: http://localhost:3001 (admin/admin)
- **Kibana**: http://localhost:5601

## Production Deployment

### Docker Compose Deployment

1. **Build Production Images**
   ```bash
   make build-images
   ```

2. **Deploy Full Stack**
   ```bash
   make deploy-local
   ```

3. **Verify Deployment**
   ```bash
   make health-check
   ```

### Kubernetes Deployment (Advanced)

For Kubernetes deployment, use the provided Helm charts:

```bash
# Install Helm chart
helm install adaptive-learning ./k8s/helm-chart \
  --namespace adaptive-learning \
  --create-namespace \
  --values ./k8s/values-production.yaml
```

### Environment Configuration

Create environment-specific configuration files:

- `docker-compose.staging.yml` - Staging environment
- `docker-compose.prod.yml` - Production environment

Key environment variables:

```bash
# Database Configuration
POSTGRES_URL=jdbc:postgresql://postgres:5432/adaptive_learning
MONGODB_URI=mongodb://admin:password@mongodb:27017/adaptive_learning_content

# Security
JWT_SECRET=your-jwt-secret
ENCRYPTION_KEY=your-encryption-key

# External Services
INFLUXDB_TOKEN=your-influxdb-token
KAFKA_BOOTSTRAP_SERVERS=kafka:29092

# Monitoring
PROMETHEUS_ENABLED=true
GRAFANA_ADMIN_PASSWORD=secure-password
```

## Monitoring and Observability

### Metrics Collection

The platform collects comprehensive metrics:

- **Application Metrics**: Response times, error rates, throughput
- **Behavioral Metrics**: Event processing, adaptation response times
- **Infrastructure Metrics**: CPU, memory, disk, network usage
- **Business Metrics**: Active users, learning sessions, adaptations

### Key Performance Indicators (KPIs)

1. **Behavioral Adaptation Response Time**: Target <200ms
2. **System Availability**: Target >99.9%
3. **Error Rate**: Target <1%
4. **Behavioral Event Processing**: Target >100 events/second

### Grafana Dashboards

Access pre-configured dashboards at http://localhost:3001:

- **Adaptive Learning Overview**: System health and key metrics
- **Behavioral Analytics**: Real-time behavioral event monitoring
- **Infrastructure Monitoring**: Resource usage and performance
- **Application Performance**: Service-specific metrics

### Alerting

Alerts are configured for:

- Service downtime
- High response times (>500ms)
- Error rate spikes (>5%)
- Resource exhaustion (CPU >80%, Memory >85%)
- Behavioral adaptation failures

## Performance Monitoring

### Automated Performance Monitoring

Run the performance monitoring script:

```bash
# One-time check
python monitoring/performance-monitor.py --once

# Continuous monitoring (30-second intervals)
python monitoring/performance-monitor.py --interval 30

# Monitor staging environment
python monitoring/performance-monitor.py --base-url https://staging.adaptive-learning.com
```

### Performance Benchmarks

Expected performance benchmarks:

| Metric | Target | Critical Threshold |
|--------|--------|--------------------|
| Behavioral Adaptation Response | <200ms | >500ms |
| API Gateway Response | <100ms | >300ms |
| Database Query Time | <50ms | >200ms |
| AI Model Inference | <150ms | >400ms |
| Frontend Load Time | <2s | >5s |

### Load Testing

Run performance tests:

```bash
make performance-test
```

This executes k6 load tests simulating:
- 100 concurrent users
- Behavioral event processing
- Content adaptation requests
- Progress tracking updates

## Backup and Recovery

### Automated Backups

```bash
# Create backup of all data
make backup-data

# Restore from specific backup
make restore-data BACKUP_DATE=20231218-143000
```

### Backup Schedule

Production backups are automated:

- **Database Backups**: Daily at 2 AM UTC
- **Configuration Backups**: Weekly
- **Log Archives**: Monthly
- **Retention**: 30 days for daily, 12 weeks for weekly, 12 months for monthly

### Disaster Recovery

1. **Database Recovery**
   ```bash
   # Stop services
   make stop
   
   # Restore data
   make restore-data BACKUP_DATE=<backup-date>
   
   # Restart services
   make start
   ```

2. **Service Recovery**
   ```bash
   # Check service status
   make health-check
   
   # Restart failed services
   docker-compose restart <service-name>
   ```

## Troubleshooting

### Common Issues

1. **Services Won't Start**
   ```bash
   # Check logs
   make logs
   
   # Check port conflicts
   netstat -tulpn | grep -E ':(3000|8000|808[0-3]|5432|27017|6379|8086)'
   
   # Clean and restart
   make clean
   make start
   ```

2. **Database Connection Issues**
   ```bash
   # Check database health
   docker-compose exec postgres pg_isready -U postgres
   docker-compose exec mongodb mongosh --eval "db.adminCommand('ping')"
   
   # Reset databases
   docker-compose down -v
   docker-compose up -d postgres mongodb
   ```

3. **High Memory Usage**
   ```bash
   # Check memory usage
   docker stats
   
   # Adjust JVM heap sizes
   export JAVA_OPTS="-Xmx2g -Xms1g"
   
   # Restart services
   make stop && make start-backend
   ```

4. **Slow Behavioral Adaptation**
   ```bash
   # Check AI service logs
   docker-compose logs ai-services
   
   # Monitor response times
   curl -w "@curl-format.txt" -s -o /dev/null http://localhost:8000/health
   
   # Check Redis cache
   docker-compose exec redis redis-cli info memory
   ```

### Log Analysis

Key log locations:

- **Application Logs**: `./logs/<service>/`
- **Docker Logs**: `docker-compose logs <service>`
- **System Logs**: `/var/log/` (on host)

Important log patterns to monitor:

```bash
# Error patterns
grep -E "(ERROR|FATAL|Exception)" logs/*/application.log

# Performance issues
grep -E "(timeout|slow|performance)" logs/*/application.log

# Security events
grep -E "(authentication|authorization|security)" logs/*/application.log
```

### Health Checks

Comprehensive health check endpoints:

```bash
# Application health
curl http://localhost:8080/actuator/health
curl http://localhost:8000/health

# Infrastructure health
curl http://localhost:9090/-/healthy  # Prometheus
curl http://localhost:3001/api/health # Grafana

# Database connectivity
docker-compose exec postgres pg_isready
docker-compose exec mongodb mongosh --eval "db.runCommand('ping')"
```

### Performance Debugging

1. **Identify Bottlenecks**
   ```bash
   # Check service response times
   make metrics
   
   # Monitor resource usage
   docker stats --no-stream
   
   # Analyze slow queries
   docker-compose exec postgres psql -U postgres -c "SELECT * FROM pg_stat_activity WHERE state = 'active';"
   ```

2. **Memory Profiling**
   ```bash
   # Java heap dumps
   docker-compose exec user-management-service jcmd 1 GC.run_finalization
   
   # Python memory profiling
   docker-compose exec ai-services python -m memory_profiler main.py
   ```

3. **Network Analysis**
   ```bash
   # Check network latency
   docker-compose exec api-gateway ping user-management-service
   
   # Monitor network traffic
   docker-compose exec api-gateway netstat -i
   ```

## Security Considerations

### Production Security Checklist

- [ ] Change default passwords
- [ ] Enable HTTPS/TLS
- [ ] Configure firewall rules
- [ ] Set up VPN access
- [ ] Enable audit logging
- [ ] Configure backup encryption
- [ ] Set up intrusion detection
- [ ] Regular security updates

### Monitoring Security Events

```bash
# Check authentication failures
grep "authentication failed" logs/*/security.log

# Monitor privilege escalation
grep "privilege" logs/*/audit.log

# Check data access patterns
grep "data export" logs/*/privacy.log
```

## Maintenance

### Regular Maintenance Tasks

1. **Weekly**
   - Review performance metrics
   - Check error logs
   - Verify backup integrity
   - Update security patches

2. **Monthly**
   - Update dependencies
   - Review capacity planning
   - Analyze usage patterns
   - Security audit

3. **Quarterly**
   - Performance optimization
   - Disaster recovery testing
   - Security penetration testing
   - Architecture review

### Scaling Considerations

- **Horizontal Scaling**: Add more service instances
- **Vertical Scaling**: Increase resource allocation
- **Database Scaling**: Read replicas, sharding
- **Caching**: Redis cluster, CDN integration
- **Load Balancing**: Multiple API gateway instances

For detailed scaling instructions, see [SCALING.md](SCALING.md).