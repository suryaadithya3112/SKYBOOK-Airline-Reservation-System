@echo off
REM Maven wrapper script for Airline Reservation System
setlocal
set "MAVEN_DIR=C:\Users\Lenovo\apache-maven-3.9.9\bin"
if exist "%MAVEN_DIR%\mvn.cmd" (
    "%MAVEN_DIR%\mvn.cmd" %*
) else (
    mvn %*
)
endlocal
