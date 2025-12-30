@echo off
echo Starting Simple Auth Server...
start /b node auth-server.js

echo Waiting for auth server to start...
timeout /t 3 /nobreak > nul

echo Starting AI Services...
cd ai-services
start /b python main.py
cd ..

echo All services started!
echo Auth Server: http://localhost:8080
echo AI Services: http://localhost:8000