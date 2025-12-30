@echo off
echo Starting User Management Service with debug logging...
cd user-management-service\target
java -Dlogging.level.root=DEBUG -jar user-management-service-1.0.0-SNAPSHOT.jar > ..\..\user-service-debug.log 2>&1
echo Service stopped. Check user-service-debug.log for details.
pause