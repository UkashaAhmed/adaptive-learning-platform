package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.AnimationSpeed;
import com.adaptivelearning.models.enums.ContrastLevel;
import com.adaptivelearning.models.enums.SensitivityLevel;
import com.adaptivelearning.users.dto.SensoryProfileUpdateRequest;
import com.adaptivelearning.users.exception.ResourceNotFoundException;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.SensoryProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SensoryProfileServiceTest {
    
    @Mock
    private SensoryProfileRepository sensoryProfileRepository;
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @InjectMocks
    private SensoryProfileService sensoryProfileService;
    
    private ChildProfile testChildProfile;
    private SensoryProfile testSensoryProfile;
    
    @BeforeEach
    void setUp() {
        testSensoryProfile = new SensoryProfile();
        testSensoryProfile.setId(1L);
        testSensoryProfile.setSoundSensitivity(SensitivityLevel.NORMAL);
        testSensoryProfile.setVisualSensitivity(SensitivityLevel.NORMAL);
        testSensoryProfile.setVolumeLevel(50);
        testSensoryProfile.setBrightnessLevel(50);
        
        testChildProfile = new ChildProfile();
        testChildProfile.setId(1L);
        testChildProfile.setFirstName("Test");
        testChildProfile.setAge(8);
        testChildProfile.setSensoryProfile(testSensoryProfile);
    }
    
    @Test
    void getSensoryProfile_ShouldReturnProfile() {
        // Given
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.of(testChildProfile));
        
        // When
        SensoryProfile result = sensoryProfileService.getSensoryProfile(1L);
        
        // Then
        assertNotNull(result);
        assertEquals(testSensoryProfile.getId(), result.getId());
    }
    
    @Test
    void getSensoryProfile_ChildNotFound_ShouldThrowException() {
        // Given
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(ResourceNotFoundException.class, 
            () -> sensoryProfileService.getSensoryProfile(1L));
    }
    
    @Test
    void updateSensoryProfile_ShouldUpdateSuccessfully() {
        // Given
        SensoryProfileUpdateRequest request = new SensoryProfileUpdateRequest();
        request.setSoundSensitivity(SensitivityLevel.HIGH);
        request.setVolumeLevel(30);
        request.setAnimationSpeed(AnimationSpeed.SLOW);
        
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.of(testChildProfile));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenReturn(testSensoryProfile);
        
        // When
        SensoryProfile result = sensoryProfileService.updateSensoryProfile(1L, request);
        
        // Then
        assertNotNull(result);
        verify(sensoryProfileRepository).save(testSensoryProfile);
        assertEquals(SensitivityLevel.HIGH, testSensoryProfile.getSoundSensitivity());
        assertEquals(30, testSensoryProfile.getVolumeLevel());
        assertEquals(AnimationSpeed.SLOW, testSensoryProfile.getAnimationSpeed());
    }
    
    @Test
    void updateSensoryProfile_PartialUpdate_ShouldUpdateOnlyProvidedFields() {
        // Given
        SensoryProfileUpdateRequest request = new SensoryProfileUpdateRequest();
        request.setVolumeLevel(25);
        // Other fields are null and should not be updated
        
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.of(testChildProfile));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenReturn(testSensoryProfile);
        
        // When
        SensoryProfile result = sensoryProfileService.updateSensoryProfile(1L, request);
        
        // Then
        assertNotNull(result);
        assertEquals(25, testSensoryProfile.getVolumeLevel());
        assertEquals(SensitivityLevel.NORMAL, testSensoryProfile.getSoundSensitivity()); // Should remain unchanged
    }
    
    @Test
    void applyEmergencySensoryReduction_ShouldApplyEmergencySettings() {
        // Given
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.of(testChildProfile));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenReturn(testSensoryProfile);
        
        // When
        SensoryProfile result = sensoryProfileService.applyEmergencySensoryReduction(1L);
        
        // Then
        assertNotNull(result);
        verify(sensoryProfileRepository).save(testSensoryProfile);
        assertEquals(10, testSensoryProfile.getVolumeLevel());
        assertEquals(20, testSensoryProfile.getBrightnessLevel());
        assertEquals(AnimationSpeed.SLOW, testSensoryProfile.getAnimationSpeed());
        assertEquals(ContrastLevel.HIGH, testSensoryProfile.getContrastLevel());
    }
    
    @Test
    void resetToDefaults_ShouldResetAllSettings() {
        // Given
        // Set some non-default values first
        testSensoryProfile.setSoundSensitivity(SensitivityLevel.HIGH);
        testSensoryProfile.setVolumeLevel(10);
        testSensoryProfile.setAnimationSpeed(AnimationSpeed.SLOW);
        
        when(childProfileRepository.findByIdWithSensoryProfile(1L))
            .thenReturn(Optional.of(testChildProfile));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenReturn(testSensoryProfile);
        
        // When
        SensoryProfile result = sensoryProfileService.resetToDefaults(1L);
        
        // Then
        assertNotNull(result);
        verify(sensoryProfileRepository).save(testSensoryProfile);
        assertEquals(SensitivityLevel.NORMAL, testSensoryProfile.getSoundSensitivity());
        assertEquals(SensitivityLevel.NORMAL, testSensoryProfile.getVisualSensitivity());
        assertEquals(SensitivityLevel.NORMAL, testSensoryProfile.getMotionSensitivity());
        assertEquals(AnimationSpeed.NORMAL, testSensoryProfile.getAnimationSpeed());
        assertEquals(ContrastLevel.NORMAL, testSensoryProfile.getContrastLevel());
        assertEquals(50, testSensoryProfile.getVolumeLevel());
        assertEquals(50, testSensoryProfile.getBrightnessLevel());
    }
}