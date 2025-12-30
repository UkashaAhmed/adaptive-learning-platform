@echo off
echo Starting database services for Adaptive Learning Platform...

echo Starting PostgreSQL, MongoDB, Redis, and InfluxDB...
docker-compose up -d postgres mongodb redis influxdb

echo Waiting for databases to be ready...
timeout /t 30

echo Databases should now be ready!
echo You can now start the application services with: docker-compose up -d

pause