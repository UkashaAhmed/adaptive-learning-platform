package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.users.dto.SensoryProfileUpdateRequest;
import com.adaptivelearning.users.exception.ResourceNotFoundException;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.SensoryProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service for managing sensory preferences and settings
 * Handles real-time sensory adjustments and profile management
 */
@Service
@Transactional
public class SensoryProfileService {
    
    private final SensoryProfileRepository sensoryProfileRepository;
    private final ChildProfileRepository childProfileRepository;
    
    @Autowired
    public SensoryProfileService(SensoryProfileRepository sensoryProfileRepository,
                                ChildProfileRepository childProfileRepository) {
        this.sensoryProfileRepository = sensoryProfileRepository;
        this.childProfileRepository = childProfileRepository;
    }
    
    /**
     * Get sensory profile for a child
     */
    @Transactional(readOnly = true)
    public SensoryProfile getSensoryProfile(Long childId) {
        ChildProfile child = childProfileRepository.findByIdWithSensoryProfile(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + childId));
        
        return child.getSensoryProfile();
    }
    
    /**
     * Update sensory profile settings
     * Supports real-time adjustments for sensory control panel
     */
    public SensoryProfile updateSensoryProfile(Long childId, SensoryProfileUpdateRequest request) {
        ChildProfile child = childProfileRepository.findByIdWithSensoryProfile(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + childId));
        
        SensoryProfile sensoryProfile = child.getSensoryProfile();
        
        // Update only non-null fields to support partial updates
        if (request.getSoundSensitivity() != null) {
            sensoryProfile.setSoundSensitivity(request.getSoundSensitivity());
        }
        
        if (request.getVisualSensitivity() != null) {
            sensoryProfile.setVisualSensitivity(request.getVisualSensitivity());
        }
        
        if (request.getMotionSensitivity() != null) {
            sensoryProfile.setMotionSensitivity(request.getMotionSensitivity());
        }
        
        if (request.getPreferredColors() != null) {
            sensoryProfile.setPreferredColors(request.getPreferredColors());
        }
        
        if (request.getAnimationSpeed() != null) {
            sensoryProfile.setAnimationSpeed(request.getAnimationSpeed());
        }
        
        if (request.getContrastLevel() != null) {
            sensoryProfile.setContrastLevel(request.getContrastLevel());
        }
        
        if (request.getVolumeLevel() != null) {
            sensoryProfile.setVolumeLevel(request.getVolumeLevel());
        }
        
        if (request.getBrightnessLevel() != null) {
            sensoryProfile.setBrightnessLevel(request.getBrightnessLevel());
        }
        
        return sensoryProfileRepository.save(sensoryProfile);
    }
    
    /**
     * Apply emergency sensory reduction settings
     * Used when sensory overload is detected
     */
    public SensoryProfile applyEmergencySensoryReduction(Long childId) {
        SensoryProfileUpdateRequest emergencySettings = new SensoryProfileUpdateRequest();
        emergencySettings.setVolumeLevel(10);
        emergencySettings.setBrightnessLevel(20);
        emergencySettings.setAnimationSpeed(com.adaptivelearning.models.enums.AnimationSpeed.SLOW);
        emergencySettings.setContrastLevel(com.adaptivelearning.models.enums.ContrastLevel.HIGH);
        
        return updateSensoryProfile(childId, emergencySettings);
    }
    
    /**
     * Reset sensory profile to default settings
     */
    public SensoryProfile resetToDefaults(Long childId) {
        ChildProfile child = childProfileRepository.findByIdWithSensoryProfile(childId)
                .orElseThrow(() -> new ResourceNotFoundException("Child profile not found with id: " + childId));
        
        SensoryProfile sensoryProfile = child.getSensoryProfile();
        
        // Reset to default values
        sensoryProfile.setSoundSensitivity(com.adaptivelearning.models.enums.SensitivityLevel.NORMAL);
        sensoryProfile.setVisualSensitivity(com.adaptivelearning.models.enums.SensitivityLevel.NORMAL);
        sensoryProfile.setMotionSensitivity(com.adaptivelearning.models.enums.SensitivityLevel.NORMAL);
        sensoryProfile.setAnimationSpeed(com.adaptivelearning.models.enums.AnimationSpeed.NORMAL);
        sensoryProfile.setContrastLevel(com.adaptivelearning.models.enums.ContrastLevel.NORMAL);
        sensoryProfile.setVolumeLevel(50);
        sensoryProfile.setBrightnessLevel(50);
        
        return sensoryProfileRepository.save(sensoryProfile);
    }
}