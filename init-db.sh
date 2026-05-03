#!/bin/bash
# Initialize PostgreSQL database

echo "Initializing OTP Service database..."

PGPASSWORD=otp_password psql -h localhost -U otp_user -d otp_service << EOF

-- Create Users table
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('ADMIN', 'USER')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create OTP Config table
CREATE TABLE IF NOT EXISTS otp_config (
    id SERIAL PRIMARY KEY,
    code_length INT DEFAULT 6,
    ttl_seconds INT DEFAULT 300,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create OTP Codes table
CREATE TABLE IF NOT EXISTS otp_codes (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    operation_id VARCHAR(255),
    code VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert default config if not exists
INSERT INTO otp_config (code_length, ttl_seconds) 
SELECT 6, 300 
WHERE NOT EXISTS (SELECT 1 FROM otp_config);

-- Create default admin if not exists
INSERT INTO users (login, password_hash, role) 
SELECT 'admin', '\$2a\$10\$slYQmyNdGzSt6ffvgL2q2OPST9/PgBkqquzi.Ks7KIUgO2t0jKMm2', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE login = 'admin');

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_otp_user_id ON otp_codes(user_id);
CREATE INDEX IF NOT EXISTS idx_otp_status ON otp_codes(status);
CREATE INDEX IF NOT EXISTS idx_otp_expires_at ON otp_codes(expires_at);
CREATE INDEX IF NOT EXISTS idx_users_login ON users(login);

EOF

echo "Database initialization complete!"
