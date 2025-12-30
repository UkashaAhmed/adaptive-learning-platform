-- Create core tables for the adaptive learning platform

-- Create sensory_profiles table
CREATE TABLE sensory_profiles (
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
CREATE TABLE child_profiles (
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

-- Create child_neurodivergences table for many-to-many relationship
CREATE TABLE child_neurodivergences (
    child_id BIGINT NOT NULL REFERENCES child_profiles(id) ON DELETE CASCADE,
    neurodivergence VARCHAR(50) NOT NULL,
    PRIMARY KEY (child_id, neurodivergence)
);

-- Create learning_sessions table
CREATE TABLE learning_sessions (
    id BIGSERIAL PRIMARY KEY,
    child_id BIGINT NOT NULL REFERENCES child_profiles(id) ON DELETE CASCADE,
    session_id VARCHAR(255) UNIQUE NOT NULL,
    subject VARCHAR(50),
    learning_module_id VARCHAR(255),
    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP,
    duration_minutes INTEGER,
    tasks_completed INTEGER DEFAULT 0,
    tasks_attempted INTEGER DEFAULT 0,
    accuracy_percentage DOUBLE PRECISION,
    focus_score DOUBLE PRECISION,
    engagement_score DOUBLE PRECISION,
    adaptations_made INTEGER DEFAULT 0,
    session_notes TEXT,
    completed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create behavioral_events table
CREATE TABLE behavioral_events (
    id BIGSERIAL PRIMARY KEY,
    child_id BIGINT NOT NULL REFERENCES child_profiles(id) ON DELETE CASCADE,
    learning_session_id BIGINT REFERENCES learning_sessions(id) ON DELETE CASCADE,
    event_type VARCHAR(50) NOT NULL,
    interaction_data JSONB,
    context_data JSONB,
    timestamp TIMESTAMP NOT NULL,
    session_id VARCHAR(255),
    duration_ms BIGINT,
    response_time_ms BIGINT,
    accuracy DOUBLE PRECISION,
    confidence_score DOUBLE PRECISION,
    adaptation_triggered BOOLEAN DEFAULT FALSE,
    adaptation_type VARCHAR(100),
    learning_module_id VARCHAR(255),
    activity_id VARCHAR(255),
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_child_profiles_age ON child_profiles(age);
CREATE INDEX idx_child_profiles_active ON child_profiles(active);
CREATE INDEX idx_learning_sessions_child_id ON learning_sessions(child_id);
CREATE INDEX idx_learning_sessions_session_id ON learning_sessions(session_id);
CREATE INDEX idx_learning_sessions_start_time ON learning_sessions(start_time);
CREATE INDEX idx_behavioral_events_child_id ON behavioral_events(child_id);
CREATE INDEX idx_behavioral_events_session_id ON behavioral_events(session_id);
CREATE INDEX idx_behavioral_events_timestamp ON behavioral_events(timestamp);
CREATE INDEX idx_behavioral_events_event_type ON behavioral_events(event_type);

-- Create function to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Create triggers to automatically update updated_at
CREATE TRIGGER update_sensory_profiles_updated_at BEFORE UPDATE ON sensory_profiles FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_child_profiles_updated_at BEFORE UPDATE ON child_profiles FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER update_learning_sessions_updated_at BEFORE UPDATE ON learning_sessions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();