-- Insert default data for the adaptive learning platform

-- Insert default admin user
INSERT INTO users (email, password, first_name, last_name, role, active) VALUES
('admin@adaptivelearning.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2uheWG/igi.', 'Admin', 'User', 'ADMIN', true);

-- Insert sample sensory profile
INSERT INTO sensory_profiles (sound_sensitivity, visual_sensitivity, motion_sensitivity, preferred_colors, animation_speed, contrast_level, volume_level, brightness_level) VALUES
('NORMAL', 'NORMAL', 'NORMAL', 'blue,green,purple', 'NORMAL', 'NORMAL', 50, 50);

-- Insert sample child profile
INSERT INTO child_profiles (first_name, last_name, age, sensory_profile_id, parent_email, teacher_email, notes, active, coppa_compliant, ferpa_compliant) VALUES
('Sample', 'Child', 8, 1, 'parent@example.com', 'teacher@example.com', 'Sample child profile for testing', true, true, true);

-- Insert sample neurodivergence
INSERT INTO child_neurodivergences (child_id, neurodivergence) VALUES
(1, 'ADHD');

-- Insert default data retention policies (if not already inserted by V2)
INSERT INTO data_retention_policies (data_type, retention_period_days, description, legal_basis) VALUES
('CHILD_PROFILE', 2555, 'Child profile data including name, age, and basic information', 'FERPA requires 7 years retention for educational records'),
('BEHAVIORAL_DATA', 1095, 'Behavioral interaction data and learning patterns', 'Business requirement for learning analytics'),
('LEARNING_SESSION', 1095, 'Learning session records and progress data', 'Educational progress tracking'),
('SENSORY_PROFILE', 2555, 'Sensory preferences and accessibility settings', 'Accessibility accommodation records'),
('PARENTAL_CONSENT', 2555, 'Parental consent records for compliance', 'Legal compliance documentation')
ON CONFLICT (data_type) DO NOTHING;