-- Add device info columns to users table
ALTER TABLE users 
ADD COLUMN phone_model VARCHAR(255),
ADD COLUMN os_version VARCHAR(100),
ADD COLUMN platform VARCHAR(20) CHECK (platform IN ('ios', 'android'));
