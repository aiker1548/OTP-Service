#!/bin/bash

# OTP Service startup script

echo "======================================"
echo "OTP Service - Startup Script"
echo "======================================"
echo ""

# Wait for database
echo "[1/3] Waiting for database to be ready..."
until PGPASSWORD=otp_password psql -h localhost -U otp_user -d otp_service -c "SELECT 1" > /dev/null 2>&1; do
  echo "  Database not ready yet, waiting..."
  sleep 2
done
echo "  ✓ Database is ready!"
echo ""

# Initialize database schema
echo "[2/3] Initializing database schema..."
PGPASSWORD=otp_password psql -h localhost -U otp_user -d otp_service -f init.sql > /dev/null 2>&1
if [ $? -eq 0 ]; then
  echo "  ✓ Database schema initialized!"
else
  echo "  ⚠ Database schema already initialized (or custom setup)"
fi
echo ""

# Create logs directory
echo "[3/3] Setting up application..."
mkdir -p logs
echo "  ✓ Logs directory created!"
echo ""

# Run the application
echo "======================================"
echo "Starting OTP Service on port 8080"
echo "======================================"
echo ""
echo "Default Admin Credentials:"
echo "  Login: admin"
echo "  Password: admin"
echo ""
echo "API Documentation: See README.md"
echo ""

java -jar target/otp-service-1.0.0.jar
