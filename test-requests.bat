@echo off
REM Test script for OTP Service API

echo ===== OTP Service API Test Script =====
echo.

set SERVER=http://localhost:8080

echo [1] Registering a new user...
set USER_JSON={"login":"testuser","password":"password123","role":"USER"}
for /f "tokens=*" %%A in ('curl -s -X POST %SERVER%/auth/register -H "Content-Type: application/json" -d "%USER_JSON%"') do set REGISTER_RESULT=%%A
echo %REGISTER_RESULT%
echo.

echo [2] Admin login...
set LOGIN_JSON={"login":"admin","password":"admin"}
for /f "tokens=*" %%A in ('curl -s -X POST %SERVER%/auth/login -H "Content-Type: application/json" -d "%LOGIN_JSON%"') do set ADMIN_LOGIN=%%A
echo %ADMIN_LOGIN%
set ADMIN_TOKEN=eyJhbGciOiJIUzI1NiJ9
echo Note: Copy the actual token from response above
echo.

echo [3] User login...
set USER_LOGIN_JSON={"login":"testuser","password":"password123"}
for /f "tokens=*" %%A in ('curl -s -X POST %SERVER%/auth/login -H "Content-Type: application/json" -d "%USER_LOGIN_JSON%"') do set USER_LOGIN=%%A
echo %USER_LOGIN%
echo.

echo [4] Generating OTP code...
echo (Use the token from user login above)
echo curl -X POST %SERVER%/user/otp/generate -H "Authorization: Bearer YOUR_USER_TOKEN"
echo.

echo [5] Validating OTP code...
echo (Use code from generated response)
echo curl -X POST %SERVER%/user/otp/validate -H "Authorization: Bearer YOUR_USER_TOKEN" -H "Content-Type: application/json" -d "{\"code\":\"123456\"}"
echo.

echo [6] Admin: Get all users...
echo curl -X GET %SERVER%/admin/users -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
echo.

echo [7] Admin: Update OTP config...
echo curl -X POST %SERVER%/admin/config/update -H "Authorization: Bearer YOUR_ADMIN_TOKEN" -H "Content-Type: application/json" -d "{\"codeLength\":6,\"ttlSeconds\":300}"
echo.

echo Done! Replace YOUR_USER_TOKEN and YOUR_ADMIN_TOKEN with actual tokens from login responses.
