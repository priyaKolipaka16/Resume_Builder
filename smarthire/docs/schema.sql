-- Reference schema. Tables are created automatically by JPA (spring.jpa.hibernate.ddl-auto=update).
CREATE DATABASE IF NOT EXISTS smarthire;
USE smarthire;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(254) NOT NULL UNIQUE,
  phone VARCHAR(20) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  email_verified BIT NOT NULL,
  phone_verified BIT NOT NULL,
  created_at DATETIME(6) NOT NULL
);

CREATE TABLE IF NOT EXISTS otp_tokens (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  channel VARCHAR(10) NOT NULL,           -- EMAIL (phone codes are held by Twilio Verify)
  code_hash VARCHAR(255) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  attempts INT NOT NULL,
  consumed BIT NOT NULL,
  created_at DATETIME(6) NOT NULL,
  INDEX idx_otp_user_channel (user_id, channel)
);

CREATE TABLE IF NOT EXISTS candidate_profiles (
  user_id BIGINT PRIMARY KEY,
  headline VARCHAR(150),
  education VARCHAR(2000),
  experience_summary VARCHAR(4000),
  location VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS resumes (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  stored_filename VARCHAR(80) NOT NULL,
  original_filename VARCHAR(255) NOT NULL,
  content_type VARCHAR(100) NOT NULL,
  size_bytes BIGINT NOT NULL,
  parse_status VARCHAR(10) NOT NULL,      -- PARSED, EMPTY, FAILED
  extracted_skills TEXT,                  -- JSON array
  extracted_sections TEXT,                -- JSON object
  uploaded_at DATETIME(6) NOT NULL,
  INDEX idx_resume_user (user_id)
);
