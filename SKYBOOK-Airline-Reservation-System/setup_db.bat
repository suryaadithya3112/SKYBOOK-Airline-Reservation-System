@echo off
REM ==============================================================================
REM SKYBOOK Airline Reservation System V2.0 - Automated Database Setup Script
REM ==============================================================================
REM This script initializes the MySQL 8.0+ database from scratch:
REM   1. Base Schema (Tables: users, flights, bookings, passengers)
REM   2. Base Seed Data (Default administrator, sample customers, base flights)
REM   3. Version 2.0 Upgrade Schema (Fleet, Airports, Cancellations, Reschedulings, Payments, Coupons)
REM   4. Version 2.0 Seed Data (Airbus & Boeing Fleet, IATA Hubs, Promotional Coupons)
REM ==============================================================================
echo ==============================================================================
echo   SKYBOOK Airline Reservation System V2.0 - Database Initialization
echo ==============================================================================

set "MYSQL_EXE=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not exist "%MYSQL_EXE%" (
    where mysql.exe >nul 2>&1
    if %errorlevel% equ 0 (
        set "MYSQL_EXE=mysql.exe"
    ) else (
        echo [ERROR] mysql.exe not found in standard MySQL 8.0 directory or PATH.
        echo Please verify that MySQL Server 8.0 is installed and running.
        echo You can add MySQL bin directory to your Windows PATH environment variable.
        pause
        exit /b 1
    )
)

echo Using MySQL client: %MYSQL_EXE%
echo Please enter your MySQL root password when prompted below.
echo.

echo [1/4] Creating base database schema and core tables (sql/schema.sql)...
"%MYSQL_EXE%" -u root -p -e "source sql/schema.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/schema.sql. Please verify your password and server status.
    pause
    exit /b 1
)

echo.
echo [2/4] Seeding initial users, flights, and sample bookings (sql/seed_data.sql)...
"%MYSQL_EXE%" -u root -p -e "source sql/seed_data.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/seed_data.sql.
    pause
    exit /b 1
)

echo.
echo [3/4] Applying Version 2.0 schema migrations (sql/migrations/v2_upgrade_schema.sql)...
"%MYSQL_EXE%" -u root -p -e "source sql/migrations/v2_upgrade_schema.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/migrations/v2_upgrade_schema.sql.
    pause
    exit /b 1
)

echo.
echo [4/4] Seeding Version 2.0 aircraft fleet, IATA airports, and coupons (sql/migrations/v2_seed_data.sql)...
"%MYSQL_EXE%" -u root -p -e "source sql/migrations/v2_seed_data.sql"
if %errorlevel% neq 0 (
    echo [ERROR] Failed to execute sql/migrations/v2_seed_data.sql.
    pause
    exit /b 1
)

echo.
echo ==============================================================================
echo [SUCCESS] SKYBOOK V2.0 Database 'airline_db' created and seeded successfully!
echo.
echo Default Credentials:
echo   - Administrator: admin / admin123
echo   - Customer 1:    customer1 / password123
echo   - Customer 2:    customer2 / password123
echo.
echo You can now launch the application with:
echo   run.bat          (via Maven JavaFX plugin)
echo   run-jar.bat      (via Standalone Executable JAR)
echo ==============================================================================
pause
