-- Migration to add privacy and security related tables

-- Create parental consent table
CREATE TABLE parental_consents (
    id BIGSERIAL PRIMARY KEY,
    child_id BIGINT NOT NULL,
    parent_email VARCHAR(255) NOT NULL,
    consent_type VARCHAR(50) NOT NULL,
    consent_given BOOLEAN NOT NULL,
    consent_text TEXT,
    ip_address VARCHAR(45),
    user_agent TEXT,
    consent_date TIMESTAMP NOT NULL,
    expiry_date TIMESTAMP,
    revoked BOOLEAN DEFAULT FALSE,
    revoked_date TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_parental_consent_child 
        FOREIGN KEY (child_id) REFERENCES child_profiles(id) ON DELETE CASCADE
);

-- Create indexes for parental consents
CREATE INDEX idx_parental_consents_child_id ON parental_consents(child_id);
CREATE INDEX idx_parental_consents_parent_email ON parental_consents(parent_email);
CREATE INDEX idx_parental_consents_consent_type ON parental_consents(consent_type);
CREATE INDEX idx_parental_consents_expiry_date ON parental_consents(expiry_date);

-- Create data retention policies table
CREATE TABLE data_retention_policies (
    id BIGSERIAL PRIMARY KEY,
    data_type VARCHAR(100) UNIQUE NOT NULL,
    retention_period_days INTEGER NOT NULL CHECK (retention_period_days > 0),
    description TEXT,
    legal_basis TEXT,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default retention policies
INSERT INTO data_retention_policies (data_type, retention_period_days, description, legal_basis) VALUES
('CHILD_PROFILE', 2555, 'Child profile data including name, age, and basic information', 'FERPA requires 7 years retention for educational records'),
('BEHAVIORAL_DATA', 1095, 'Behavioral interaction data and learning patterns', 'Business requirement for learning analytics'),
('LEARNING_SESSION', 1095, 'Learning session records and progress data', 'Educational progress tracking'),
('SENSORY_PROFILE', 2555, 'Sensory preferences and accessibility settings', 'Accessibility accommodation records'),
('PARENTAL_CONSENT', 2555, 'Parental consent records for compliance', 'Legal compliance documentation');

-- Modify existing tables to support encryption (increase column lengths)
ALTER TABLE child_profiles 
    ALTER COLUMN parent_email TYPE VARCHAR(500),
    ALTER COLUMN teacher_email TYPE VARCHAR(500);

-- Add privacy compliance tracking columns to child_profiles
ALTER TABLE child_profiles 
    ADD COLUMN coppa_compliant BOOLEAN DEFAULT FALSE,
    ADD COLUMN ferpa_compliant BOOLEAN DEFAULT FALSE,
    ADD COLUMN last_compliance_check TIMESTAMP;

-- Create audit log table for privacy-related actions
CREATE TABLE privacy_audit_log (
    id BIGSERIAL PRIMARY KEY,
    child_id BIGINT,
    action_type VARCHAR(50) NOT NULL,
    action_description TEXT,
    performed_by VARCHAR(255),
    ip_address VARCHAR(45),
    user_agent TEXT,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_privacy_audit_child 
        FOREIGN KEY (child_id) REFERENCES child_profiles(id) ON DELETE SET NULL
);

-- Create indexes for audit log
CREATE INDEX idx_privacy_audit_child_id ON privacy_audit_log(child_id);
CREATE INDEX idx_privacy_audit_action_type ON privacy_audit_log(action_type);
CREATE INDEX idx_privacy_audit_timestamp ON privacy_audit_log(timestamp);
CREATE INDEX idx_privacy_audit_performed_by ON privacy_audit_log(performed_by);

-- Add comments for documentation
COMMENT ON TABLE parental_consents IS 'Stores parental consent records for COPPA and FERPA compliance';
COMMENT ON TABLE data_retention_policies IS 'Defines data retention periods for different types of data';
COMMENT ON TABLE privacy_audit_log IS 'Audit trail for privacy-related actions and data access';

COMMENT ON COLUMN parental_consents.consent_type IS 'Type of consent: PLATFORM_USAGE, BEHAVIORAL_DATA, EDUCATIONAL_SHARING, etc.';
COMMENT ON COLUMN parental_consents.consent_given IS 'Whether consent was granted (true) or denied (false)';
COMMENT ON COLUMN parental_consents.revoked IS 'Whether the consent has been revoked';
COMMENT ON COLUMN data_retention_policies.retention_period_days IS 'Number of days to retain data before automatic purging';