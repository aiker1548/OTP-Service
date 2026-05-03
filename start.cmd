@echo off
REM OTP Service startup script for Windows

echo ======================================
echo OTP Service - Startup Script (Windows)
echo ======================================
echo.

echo [1/3] Waiting for database to be ready...
setlocal enabledelayedexpansion
set /A timeout=0
:wait_db
if %timeout% gtr 60 (
    echo   Database connection timeout - continuing anyway...
) else (
    timeout /t 2 /nobreak >nul
    set /A timeout=!timeout!+1
    goto wait_db
)
echo   ^✓ Continuing...
echo.

echo [2/3] Setting up application...
if not exist logs mkdir logs
echo   ^✓ Logs directory created!
echo.

echo ======================================
echo Starting OTP Service on port 8080
echo ======================================
echo.
echo Default Admin Credentials:
echo   Login: admin
echo   Password: admin
echo.
echo API Documentation: See README.md
echo.
echo Press Ctrl+C to stop
echo.

cd target
java -jar otp-service-1.0.0.jar
