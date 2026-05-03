-- Create Users table
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL CHECK (role IN ('ADMIN', 'USER')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create OTP Config table
CREATE TABLE otp_config (
    id SERIAL PRIMARY KEY,
    code_length INT DEFAULT 6,
    ttl_seconds INT DEFAULT 300,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create OTP Codes table
CREATE TABLE otp_codes (
    id SERIAL PRIMARY KEY,
    user_id INT NOT NULL,
    operation_id VARCHAR(255),
    code VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Insert default config
INSERT INTO otp_config (code_length, ttl_seconds) VALUES (6, 300);

-- Create default admin
INSERT INTO users (login, password_hash, role) VALUES 
('admin', '$2a$10$slYQmyNdGzSt6ffvgL2q2OPST9/PgBkqquzi.Ks7KIUgO2t0jKMm2', 'ADMIN');

-- Indexes for performance
CREATE INDEX idx_otp_user_id ON otp_codes(user_id);
CREATE INDEX idx_otp_status ON otp_codes(status);
CREATE INDEX idx_otp_expires_at ON otp_codes(expires_at);
CREATE INDEX idx_users_login ON users(login);
