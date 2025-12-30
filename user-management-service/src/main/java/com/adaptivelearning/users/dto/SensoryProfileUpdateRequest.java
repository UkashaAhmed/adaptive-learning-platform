package com.adaptivelearning.users.dto;

import com.adaptivelearning.models.enums.AnimationSpeed;
import com.adaptivelearning.models.enums.ContrastLevel;
import com.adaptivelearning.models.enums.SensitivityLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * DTO for updating sensory profile settings
 */
public class SensoryProfileUpdateRequest {
    
    private SensitivityLevel soundSensitivity;
    
    private SensitivityLevel visualSensitivity;
    
    private SensitivityLevel motionSensitivity;
    
    private String preferredColors;
    
    private AnimationSpeed animationSpeed;
    
    private ContrastLevel contrastLevel;
    
    @Min(0)
    @Max(100)
    private Integer volumeLevel;
    
    @Min(0)
    @Max(100)
    private Integer brightnessLevel;
    
    // Constructors
    public SensoryProfileUpdateRequest() {}
    
    // Getters and Setters
    public SensitivityLevel getSoundSensitivity() {
        return soundSensitivity;
    }
    
    public void setSoundSensitivity(SensitivityLevel soundSensitivity) {
        this.soundSensitivity = soundSensitivity;
    }
    
    public SensitivityLevel getVisualSensitivity() {
        return visualSensitivity;
    }
    
    public void setVisualSensitivity(SensitivityLevel visualSensitivity) {
        this.visualSensitivity = visualSensitivity;
    }
    
    public SensitivityLevel getMotionSensitivity() {
        return motionSensitivity;
    }
    
    public void setMotionSensitivity(SensitivityLevel motionSensitivity) {
        this.motionSensitivity = motionSensitivity;
    }
    
    public String getPreferredColors() {
        return preferredColors;
    }
    
    public void setPreferredColors(String preferredColors) {
        this.preferredColors = preferredColors;
    }
    
    public AnimationSpeed getAnimationSpeed() {
        return animationSpeed;
    }
    
    public void setAnimationSpeed(AnimationSpeed animationSpeed) {
        this.animationSpeed = animationSpeed;
    }
    
    public ContrastLevel getContrastLevel() {
        return contrastLevel;
    }
    
    public void setContrastLevel(ContrastLevel contrastLevel) {
        this.contrastLevel = contrastLevel;
    }
    
    public Integer getVolumeLevel() {
        return volumeLevel;
    }
    
    public void setVolumeLevel(Integer volumeLevel) {
        this.volumeLevel = volumeLevel;
    }
    
    public Integer getBrightnessLevel() {
        return brightnessLevel;
    }
    
    public void setBrightnessLevel(Integer brightnessLevel) {
        this.brightnessLevel = brightnessLevel;
    }
}