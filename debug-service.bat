@echo off
echo Starting service with full debug output...
cd user-management-service\target
java -Xms128m -Xmx256m -Dspring.profiles.active=default -Dlogging.level.root=DEBUG -jar user-management-service-1.0.0-SNAPSHOT.jar --server.port=9001 2>&1
echo.
echo Service exited. Press any key to continue...
pause > nul