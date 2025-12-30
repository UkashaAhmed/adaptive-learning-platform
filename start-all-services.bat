@echo off
echo Starting Adaptive Learning Platform Services...

REM Set environment variables
set ENCRYPTION_KEY=dGVzdGtleWZvcmRldmVsb3BtZW50dXNlb25seQ==

echo Starting User Management Service...
start "User Management" cmd /k "java -jar user-management-service\target\user-management-service-1.0.0-SNAPSHOT.jar --server.port=8081"

echo Waiting 10 seconds...
ping -n 11 127.0.0.1 > nul

echo Starting Learning Content Service...
start "Learning Content" cmd /k "java -jar learning-content-service\target\learning-content-service-1.0.0-SNAPSHOT.jar --server.port=8082"

echo Starting Progress Tracking Service...
start "Progress Tracking" cmd /k "java -jar progress-tracking-service\target\progress-tracking-service-1.0.0-SNAPSHOT.jar --server.port=8083"

echo Starting API Gateway...
start "API Gateway" cmd /k "java -jar api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar --server.port=8080"

echo Starting AI Services...
start "AI Services" cmd /k "cd ai-services && python main.py"

echo Starting Frontend...
start "Frontend" cmd /k "cd frontend && npm start"

echo All services are starting...
echo User Management: http://localhost:8081
echo Learning Content: http://localhost:8082
echo Progress Tracking: http://localhost:8083
echo API Gateway: http://localhost:8080
echo AI Services: http://localhost:8000
echo Frontend: http://localhost:3000