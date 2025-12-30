-- Initialize database with core tables

-- Create sensory_profiles table
CREATE TABLE IF NOT EXISTS sensory_profiles (
    id BIGSERIAL PRIMARY KEY,
    sound_sensitivity VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    visual_sensitivity VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    motion_sensitivity VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    preferred_colors VARCHAR(500),
    animation_speed VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    contrast_level VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    volume_level INTEGER CHECK (volume_level >= 0 AND volume_level <= 100) DEFAULT 50,
    brightness_level INTEGER CHECK (brightness_level >= 0 AND brightness_level <= 100) DEFAULT 50,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create child_profiles table
CREATE TABLE IF NOT EXISTS child_profiles (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    age INTEGER NOT NULL CHECK (age >= 5 AND age <= 14),
    sensory_profile_id BIGINT REFERENCES sensory_profiles(id),
    parent_email VARCHAR(255),
    teacher_email VARCHAR(255),
    notes TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100),
    role VARCHAR(50) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin user
INSERT INTO users (email, password, first_name, last_name, role, active) VALUES
('admin@adaptivelearning.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ADMIN', true)
ON CONFLICT (email) DO NOTHING;