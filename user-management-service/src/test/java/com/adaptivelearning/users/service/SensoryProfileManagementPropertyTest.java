package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.AnimationSpeed;
import com.adaptivelearning.models.enums.ContrastLevel;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.enums.SensitivityLevel;
import com.adaptivelearning.users.dto.SensoryProfileUpdateRequest;
import com.adaptivelearning.users.exception.ResourceNotFoundException;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.SensoryProfileRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeTry;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for sensory profile management
 * Feature: adaptive-learning-platform, Property 3: Sensory Profile Management
 * 
 * Tests that for any sensory profile selection or environmental change, 
 * the system consistently applies sensory settings across all modules and 
 * provides accessible controls for real-time adjustments.
 * 
 * Validates: Requirements 2.1, 2.3, 2.4
 */
class SensoryProfileManagementPropertyTest {

    @Mock
    private SensoryProfileRepository sensoryProfileRepository;
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    private SensoryProfileService sensoryProfileService;

    @BeforeTry
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sensoryProfileService = new SensoryProfileService(sensoryProfileRepository, childProfileRepository);
    }

    /**
     * Property 3: Sensory Profile Management
     * 
     * For any sensory profile selection or environmental change, the system should 
     * consistently apply sensory settings across all modules and provide accessible 
     * controls for real-time adjustments.
     * 
     * This property tests that:
     * 1. Sensory settings are consistently applied (Requirements 2.1, 2.3)
     * 2. Real-time adjustments work correctly (Requirements 2.4)
     * 3. All sensory parameters are within valid ranges
     * 4. Profile updates preserve data integrity
     * 5. Settings are accessible for quick adjustments
     */
    @Property(tries = 100)
    void sensoryProfileManagementConsistency(
            @ForAll("validChildProfiles") ChildProfile child,
            @ForAll("validSensoryUpdateRequests") SensoryProfileUpdateRequest updateRequest) {
        
        // Setup mocks for this test iteration
        when(childProfileRepository.findByIdWithSensoryProfile(anyLong()))
            .thenReturn(Optional.of(child));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        SensoryProfile originalProfile = child.getSensoryProfile();
        LocalDateTime originalUpdatedAt = originalProfile.getUpdatedAt();
        
        // Test sensory profile update (Requirements 2.1, 2.4)
        SensoryProfile updatedProfile = sensoryProfileService.updateSensoryProfile(child.getId(), updateRequest);
        
        // Verify profile consistency across all settings (Requirements 2.3)
        assertNotNull(updatedProfile, "Updated profile should not be null");
        assertEquals(child.getSensoryProfile(), updatedProfile, "Profile should be consistently applied");
        
        // Verify that only non-null fields were updated (Requirements 2.4 - quick access)
        if (updateRequest.getSoundSensitivity() != null) {
            assertEquals(updateRequest.getSoundSensitivity(), updatedProfile.getSoundSensitivity(),
                "Sound sensitivity should be updated when provided");
        }
        
        if (updateRequest.getVisualSensitivity() != null) {
            assertEquals(updateRequest.getVisualSensitivity(), updatedProfile.getVisualSensitivity(),
                "Visual sensitivity should be updated when provided");
        }
        
        if (updateRequest.getMotionSensitivity() != null) {
            assertEquals(updateRequest.getMotionSensitivity(), updatedProfile.getMotionSensitivity(),
                "Motion sensitivity should be updated when provided");
        }
        
        if (updateRequest.getAnimationSpeed() != null) {
            assertEquals(updateRequest.getAnimationSpeed(), updatedProfile.getAnimationSpeed(),
                "Animation speed should be updated when provided");
        }
        
        if (updateRequest.getContrastLevel() != null) {
            assertEquals(updateRequest.getContrastLevel(), updatedProfile.getContrastLevel(),
                "Contrast level should be updated when provided");
        }
        
        if (updateRequest.getVolumeLevel() != null) {
            assertEquals(updateRequest.getVolumeLevel(), updatedProfile.getVolumeLevel(),
                "Volume level should be updated when provided");
            assertTrue(updatedProfile.getVolumeLevel() >= 0 && updatedProfile.getVolumeLevel() <= 100,
                "Volume level should be within valid range (0-100)");
        }
        
        if (updateRequest.getBrightnessLevel() != null) {
            assertEquals(updateRequest.getBrightnessLevel(), updatedProfile.getBrightnessLevel(),
                "Brightness level should be updated when provided");
            assertTrue(updatedProfile.getBrightnessLevel() >= 0 && updatedProfile.getBrightnessLevel() <= 100,
                "Brightness level should be within valid range (0-100)");
        }
        
        if (updateRequest.getPreferredColors() != null) {
            assertEquals(updateRequest.getPreferredColors(), updatedProfile.getPreferredColors(),
                "Preferred colors should be updated when provided");
        }
        
        // Verify data integrity constraints (Requirements 2.1)
        assertNotNull(updatedProfile.getSoundSensitivity(), "Sound sensitivity should never be null");
        assertNotNull(updatedProfile.getVisualSensitivity(), "Visual sensitivity should never be null");
        assertNotNull(updatedProfile.getMotionSensitivity(), "Motion sensitivity should never be null");
        assertNotNull(updatedProfile.getAnimationSpeed(), "Animation speed should never be null");
        assertNotNull(updatedProfile.getContrastLevel(), "Contrast level should never be null");
        assertNotNull(updatedProfile.getVolumeLevel(), "Volume level should never be null");
        assertNotNull(updatedProfile.getBrightnessLevel(), "Brightness level should never be null");
        
        // Verify timestamp is updated for real-time adjustments (Requirements 2.4)
        assertTrue(updatedProfile.getUpdatedAt().isAfter(originalUpdatedAt) || 
                  updatedProfile.getUpdatedAt().equals(originalUpdatedAt),
                "Updated timestamp should be current or later");
        
        // Verify repository save was called for persistence (Requirements 2.3)
        verify(sensoryProfileRepository).save(updatedProfile);
    }

    /**
     * Property test for emergency sensory reduction functionality
     * Tests that emergency settings are consistently applied across all sensory parameters
     */
    @Property(tries = 100)
    void emergencySensoryReductionConsistency(@ForAll("validChildProfiles") ChildProfile child) {
        
        // Setup mocks
        when(childProfileRepository.findByIdWithSensoryProfile(anyLong()))
            .thenReturn(Optional.of(child));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // Apply emergency sensory reduction
        SensoryProfile emergencyProfile = sensoryProfileService.applyEmergencySensoryReduction(child.getId());
        
        // Verify emergency settings are consistently applied (Requirements 2.1, 2.3)
        assertNotNull(emergencyProfile, "Emergency profile should not be null");
        assertEquals(10, emergencyProfile.getVolumeLevel(), "Emergency volume should be reduced to 10");
        assertEquals(20, emergencyProfile.getBrightnessLevel(), "Emergency brightness should be reduced to 20");
        assertEquals(AnimationSpeed.SLOW, emergencyProfile.getAnimationSpeed(), "Emergency animation should be slow");
        assertEquals(ContrastLevel.HIGH, emergencyProfile.getContrastLevel(), "Emergency contrast should be high");
        
        // Verify data integrity is maintained
        assertNotNull(emergencyProfile.getSoundSensitivity(), "Sound sensitivity should be preserved");
        assertNotNull(emergencyProfile.getVisualSensitivity(), "Visual sensitivity should be preserved");
        assertNotNull(emergencyProfile.getMotionSensitivity(), "Motion sensitivity should be preserved");
        
        // Verify repository save was called
        verify(sensoryProfileRepository).save(emergencyProfile);
    }

    /**
     * Property test for reset to defaults functionality
     * Tests that default settings are consistently applied across all parameters
     */
    @Property(tries = 100)
    void resetToDefaultsConsistency(@ForAll("validChildProfiles") ChildProfile child) {
        
        // Setup mocks
        when(childProfileRepository.findByIdWithSensoryProfile(anyLong()))
            .thenReturn(Optional.of(child));
        when(sensoryProfileRepository.save(any(SensoryProfile.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // Reset to defaults
        SensoryProfile defaultProfile = sensoryProfileService.resetToDefaults(child.getId());
        
        // Verify default settings are consistently applied (Requirements 2.1, 2.3)
        assertNotNull(defaultProfile, "Default profile should not be null");
        assertEquals(SensitivityLevel.NORMAL, defaultProfile.getSoundSensitivity(), "Default sound sensitivity should be NORMAL");
        assertEquals(SensitivityLevel.NORMAL, defaultProfile.getVisualSensitivity(), "Default visual sensitivity should be NORMAL");
        assertEquals(SensitivityLevel.NORMAL, defaultProfile.getMotionSensitivity(), "Default motion sensitivity should be NORMAL");
        assertEquals(AnimationSpeed.NORMAL, defaultProfile.getAnimationSpeed(), "Default animation speed should be NORMAL");
        assertEquals(ContrastLevel.NORMAL, defaultProfile.getContrastLevel(), "Default contrast level should be NORMAL");
        assertEquals(50, defaultProfile.getVolumeLevel(), "Default volume level should be 50");
        assertEquals(50, defaultProfile.getBrightnessLevel(), "Default brightness level should be 50");
        
        // Verify repository save was called
        verify(sensoryProfileRepository).save(defaultProfile);
    }

    /**
     * Property test for error handling when child profile is not found
     */
    @Property(tries = 50)
    void sensoryProfileManagementErrorHandling(
            @ForAll @IntRange(min = 1, max = 1000) Long nonExistentChildId,
            @ForAll("validSensoryUpdateRequests") SensoryProfileUpdateRequest updateRequest) {
        
        // Setup mock to return empty optional (child not found)
        when(childProfileRepository.findByIdWithSensoryProfile(nonExistentChildId))
            .thenReturn(Optional.empty());
        
        // Verify that ResourceNotFoundException is thrown consistently
        assertThrows(ResourceNotFoundException.class, 
            () -> sensoryProfileService.updateSensoryProfile(nonExistentChildId, updateRequest),
            "Should throw ResourceNotFoundException when child profile is not found");
        
        assertThrows(ResourceNotFoundException.class, 
            () -> sensoryProfileService.getSensoryProfile(nonExistentChildId),
            "Should throw ResourceNotFoundException when getting profile for non-existent child");
        
        assertThrows(ResourceNotFoundException.class, 
            () -> sensoryProfileService.applyEmergencySensoryReduction(nonExistentChildId),
            "Should throw ResourceNotFoundException when applying emergency reduction for non-existent child");
        
        assertThrows(ResourceNotFoundException.class, 
            () -> sensoryProfileService.resetToDefaults(nonExistentChildId),
            "Should throw ResourceNotFoundException when resetting defaults for non-existent child");
    }

    // Generators for property-based testing

    @Provide
    Arbitrary<ChildProfile> validChildProfiles() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),
            Arbitraries.integers().between(5, 14),
            validNeurodivergenceSet(),
            validSensoryProfiles()
        ).as((firstName, age, neurodivergences, sensoryProfile) -> {
            ChildProfile child = new ChildProfile();
            child.setId((long) Math.abs(firstName.hashCode() % 1000) + 1);
            child.setFirstName(firstName);
            child.setAge(age);
            child.setNeurodivergences(neurodivergences);
            child.setSensoryProfile(sensoryProfile);
            return child;
        });
    }

    @Provide
    Arbitrary<Set<Neurodivergence>> validNeurodivergenceSet() {
        return Arbitraries.of(Neurodivergence.class)
            .set()
            .ofMinSize(1)
            .ofMaxSize(3);
    }

    @Provide
    Arbitrary<SensoryProfile> validSensoryProfiles() {
        return Combinators.combine(
            Arbitraries.of(SensitivityLevel.class),
            Arbitraries.of(SensitivityLevel.class),
            Arbitraries.of(SensitivityLevel.class),
            Arbitraries.of(AnimationSpeed.class),
            Arbitraries.of(ContrastLevel.class),
            Arbitraries.integers().between(0, 100),
            Arbitraries.integers().between(0, 100),
            Arbitraries.strings().alpha().ofMaxLength(100).optional()
        ).as((soundSens, visualSens, motionSens, animSpeed, contrast, volume, brightness, colors) -> {
            SensoryProfile profile = new SensoryProfile();
            profile.setId(1L);
            profile.setSoundSensitivity(soundSens);
            profile.setVisualSensitivity(visualSens);
            profile.setMotionSensitivity(motionSens);
            profile.setAnimationSpeed(animSpeed);
            profile.setContrastLevel(contrast);
            profile.setVolumeLevel(volume);
            profile.setBrightnessLevel(brightness);
            profile.setPreferredColors(colors.orElse(null));
            profile.setCreatedAt(LocalDateTime.now().minusDays(1));
            profile.setUpdatedAt(LocalDateTime.now().minusHours(1));
            return profile;
        });
    }

    @Provide
    Arbitrary<SensoryProfileUpdateRequest> validSensoryUpdateRequests() {
        return Combinators.combine(
            Arbitraries.of(SensitivityLevel.class).optional(),
            Arbitraries.of(SensitivityLevel.class).optional(),
            Arbitraries.of(SensitivityLevel.class).optional(),
            Arbitraries.of(AnimationSpeed.class).optional(),
            Arbitraries.of(ContrastLevel.class).optional(),
            Arbitraries.integers().between(0, 100).optional(),
            Arbitraries.integers().between(0, 100).optional(),
            Arbitraries.strings().alpha().ofMaxLength(100).optional()
        ).as((soundSens, visualSens, motionSens, animSpeed, contrast, volume, brightness, colors) -> {
            SensoryProfileUpdateRequest request = new SensoryProfileUpdateRequest();
            request.setSoundSensitivity(soundSens.orElse(null));
            request.setVisualSensitivity(visualSens.orElse(null));
            request.setMotionSensitivity(motionSens.orElse(null));
            request.setAnimationSpeed(animSpeed.orElse(null));
            request.setContrastLevel(contrast.orElse(null));
            request.setVolumeLevel(volume.orElse(null));
            request.setBrightnessLevel(brightness.orElse(null));
            request.setPreferredColors(colors.orElse(null));
            return request;
        });
    }
}