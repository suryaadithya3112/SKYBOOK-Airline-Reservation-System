@echo off
REM ==============================================================================
REM SKYBOOK Version 2.0 - Database Migration & Upgrade Script
REM Upgrades existing database schema to V2.0 and seeds fleet, airports, and coupons
REM ==============================================================================
echo ==============================================================================
echo   SKYBOOK Airline Reservation System - V2.0 Database Migration
echo ==============================================================================

set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL_EXE%" (
    where mysql.exe >nul 2>&1
    if %errorlevel% equ 0 (
        set "MYSQL_EXE=mysql.exe"
    ) else (
        echo [ERROR] mysql.exe not found in standard MySQL directory or PATH.
        echo Please ensure MySQL Server 8.0 is running and in your PATH.
        pause
        exit /b 1
    )
)

echo Using MySQL client: %MYSQL_EXE%
echo Please enter your MySQL root password when prompted below:
echo.

echo [1/2] Applying Version 2.0 schema migrations (airports, aircraft, coupons, payments)...
"%MYSQL_EXE%" -u root -p -e "source sql/migrations/v2_upgrade_schema.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/migrations/v2_upgrade_schema.sql.
    pause
    exit /b 1
)

echo.
echo [2/2] Seeding Version 2.0 fleet, airport IATA codes, and promotional coupons...
"%MYSQL_EXE%" -u root -p -e "source sql/migrations/v2_seed_data.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/migrations/v2_seed_data.sql.
    pause
    exit /b 1
)

echo.
echo ==============================================================================
echo [SUCCESS] Database 'airline_db' successfully upgraded to Version 2.0!
echo ==============================================================================
pause
