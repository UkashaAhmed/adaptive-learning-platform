.PHONY: help start stop build test clean install

help: ## Show this help message
	@echo 'Usage: make [target]'
	@echo ''
	@echo 'Targets:'
	@awk 'BEGIN {FS = ":.*?## "} /^[a-zA-Z_-]+:.*?## / {printf "  %-15s %s\n", $$1, $$2}' $(MAKEFILE_LIST)

install: ## Install all dependencies
	@echo "Installing Java dependencies..."
	mvn clean install -DskipTests
	@echo "Installing Frontend dependencies..."
	cd frontend && npm install
	@echo "Installing AI service dependencies..."
	cd ai-services && pip install -r requirements.txt

start-infra: ## Start infrastructure services (databases, kafka)
	docker-compose up -d postgres mongodb redis influxdb kafka zookeeper

start-ai: ## Start AI services
	cd ai-services && python main.py &

start-backend: ## Start all Java backend services
	cd api-gateway && mvn spring-boot:run &
	cd user-management-service && mvn spring-boot:run &
	cd learning-content-service && mvn spring-boot:run &
	cd progress-tracking-service && mvn spring-boot:run &

start-frontend: ## Start React frontend
	cd frontend && npm start

start: start-infra ## Start all services
	@echo "Starting infrastructure..."
	@sleep 10
	@echo "Starting AI services..."
	make start-ai
	@sleep 5
	@echo "Starting backend services..."
	make start-backend
	@sleep 10
	@echo "Starting frontend..."
	make start-frontend

stop: ## Stop all services
	docker-compose down
	pkill -f "spring-boot:run" || true
	pkill -f "python main.py" || true
	pkill -f "npm start" || true

build: ## Build all services
	mvn clean package -DskipTests
	cd frontend && npm run build
	docker build -t adaptive-learning-ai ./ai-services

test: ## Run all tests
	mvn test
	cd frontend && npm test -- --run
	cd ai-services && pytest

test-integration: ## Run integration tests
	cd integration-tests && ./run-integration-tests.sh

test-all: test test-integration ## Run all tests including integration tests

clean: ## Clean build artifacts
	mvn clean
	cd frontend && rm -rf build node_modules
	cd ai-services && rm -rf __pycache__ .pytest_cache

logs: ## Show docker logs
	docker-compose logs -f

# Monitoring and Deployment Commands

start-monitoring: ## Start monitoring stack (Prometheus, Grafana, ELK)
	docker-compose up -d prometheus grafana elasticsearch kibana logstash

stop-monitoring: ## Stop monitoring stack
	docker-compose stop prometheus grafana elasticsearch kibana logstash

monitoring-logs: ## Show monitoring service logs
	docker-compose logs -f prometheus grafana elasticsearch kibana logstash

build-images: ## Build all Docker images
	docker build -t adaptive-learning/api-gateway -f api-gateway/Dockerfile .
	docker build -t adaptive-learning/user-management -f user-management-service/Dockerfile .
	docker build -t adaptive-learning/learning-content -f learning-content-service/Dockerfile .
	docker build -t adaptive-learning/progress-tracking -f progress-tracking-service/Dockerfile .
	docker build -t adaptive-learning/ai-services -f ai-services/Dockerfile ./ai-services
	docker build -t adaptive-learning/frontend -f frontend/Dockerfile ./frontend

deploy-local: build-images ## Deploy full stack locally with monitoring
	docker-compose up -d

deploy-staging: build-images ## Deploy to staging environment
	@echo "Deploying to staging..."
	docker-compose -f docker-compose.staging.yml up -d
	@echo "Staging deployment complete"

deploy-production: ## Deploy to production (requires confirmation)
	@echo "WARNING: This will deploy to production!"
	@read -p "Are you sure? [y/N] " -n 1 -r; \
	if [[ $$REPLY =~ ^[Yy]$$ ]]; then \
		echo "\nDeploying to production..."; \
		docker-compose -f docker-compose.prod.yml up -d; \
		echo "Production deployment complete"; \
	else \
		echo "\nDeployment cancelled"; \
	fi

health-check: ## Check health of all services
	@echo "Checking service health..."
	@curl -f http://localhost:8080/actuator/health || echo "API Gateway: DOWN"
	@curl -f http://localhost:8081/actuator/health || echo "User Management: DOWN"
	@curl -f http://localhost:8082/actuator/health || echo "Learning Content: DOWN"
	@curl -f http://localhost:8083/actuator/health || echo "Progress Tracking: DOWN"
	@curl -f http://localhost:8000/health || echo "AI Services: DOWN"
	@curl -f http://localhost:3000/health || echo "Frontend: DOWN"
	@curl -f http://localhost:9090/-/healthy || echo "Prometheus: DOWN"
	@curl -f http://localhost:3001/api/health || echo "Grafana: DOWN"

metrics: ## Show current metrics
	@echo "=== Prometheus Metrics ==="
	@curl -s http://localhost:9090/api/v1/query?query=up | jq '.data.result[] | {instance: .metric.instance, status: .value[1]}'
	@echo "\n=== AI Service Metrics ==="
	@curl -s http://localhost:8000/metrics | grep -E "(behavioral_events_total|adaptation_requests_total|ai_processing_seconds)"

backup-data: ## Backup all persistent data
	@echo "Creating data backup..."
	docker run --rm -v adaptive-learning-platform_postgres_data:/data -v $(PWD)/backups:/backup alpine tar czf /backup/postgres-$(shell date +%Y%m%d-%H%M%S).tar.gz -C /data .
	docker run --rm -v adaptive-learning-platform_mongodb_data:/data -v $(PWD)/backups:/backup alpine tar czf /backup/mongodb-$(shell date +%Y%m%d-%H%M%S).tar.gz -C /data .
	docker run --rm -v adaptive-learning-platform_influxdb_data:/data -v $(PWD)/backups:/backup alpine tar czf /backup/influxdb-$(shell date +%Y%m%d-%H%M%S).tar.gz -C /data .
	@echo "Backup complete"

restore-data: ## Restore data from backup (specify BACKUP_DATE=YYYYMMDD-HHMMSS)
	@if [ -z "$(BACKUP_DATE)" ]; then echo "Please specify BACKUP_DATE=YYYYMMDD-HHMMSS"; exit 1; fi
	@echo "Restoring data from $(BACKUP_DATE)..."
	docker run --rm -v adaptive-learning-platform_postgres_data:/data -v $(PWD)/backups:/backup alpine tar xzf /backup/postgres-$(BACKUP_DATE).tar.gz -C /data
	docker run --rm -v adaptive-learning-platform_mongodb_data:/data -v $(PWD)/backups:/backup alpine tar xzf /backup/mongodb-$(BACKUP_DATE).tar.gz -C /data
	docker run --rm -v adaptive-learning-platform_influxdb_data:/data -v $(PWD)/backups:/backup alpine tar xzf /backup/influxdb-$(BACKUP_DATE).tar.gz -C /data
	@echo "Restore complete"

performance-test: ## Run performance tests
	@echo "Running performance tests..."
	cd performance-tests && k6 run load-test.js
	@echo "Performance tests complete"

security-scan: ## Run security scans
	@echo "Running security scans..."
	docker run --rm -v $(PWD):/app aquasec/trivy fs /app
	@echo "Security scan complete"

update-dependencies: ## Update all dependencies
	@echo "Updating Java dependencies..."
	mvn versions:use-latest-versions
	@echo "Updating Node.js dependencies..."
	cd frontend && npm update
	@echo "Updating Python dependencies..."
	cd ai-services && pip-review --auto
	@echo "Dependencies updated"

generate-docs: ## Generate API documentation
	@echo "Generating API documentation..."
	mvn javadoc:aggregate
	cd frontend && npm run build-storybook
	cd ai-services && python -m pydoc -w .
	@echo "Documentation generated"