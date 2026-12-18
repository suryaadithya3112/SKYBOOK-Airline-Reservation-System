@echo off
REM ========================================================
REM Launch Airline Reservation System via Shaded Executable JAR
REM ========================================================
if not exist "target\airline-reservation-system-1.0.0.jar" (
    echo Building application package first...
    call .\mvnw.cmd package -DskipTests
)
echo Launching SKYBOOK Airlines Version 2.0 Standalone Executable JAR...
java -jar "target\airline-reservation-system-1.0.0.jar"
pause
