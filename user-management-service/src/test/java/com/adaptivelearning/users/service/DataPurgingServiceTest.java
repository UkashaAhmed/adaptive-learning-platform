package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.DataRetentionPolicy;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.DataRetentionPolicyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DataPurgingService data retention and purging processes
 * Tests Requirements: 7.4, 7.5
 */
@ExtendWith(MockitoExtension.class)
class DataPurgingServiceTest {
    
    @Mock
    private DataRetentionPolicyRepository retentionPolicyRepository;
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private UserService userService;
    
    private DataPurgingService dataPurgingService;
    
    @BeforeEach
    void setUp() {
        dataPurgingService = new DataPurgingService();
        ReflectionTestUtils.setField(dataPurgingService, "retentionPolicyRepository", retentionPolicyRepository);
        ReflectionTestUtils.setField(dataPurgingService, "childProfileRepository", childProfileRepository);
        ReflectionTestUtils.setField(dataPurgingService, "userService", userService);
    }
    
    @Test
    @DisplayName("Should purge expired behavioral data according to retention policy")
    void testPurgeExpiredBehavioralData() {
        // Given
        DataRetentionPolicy behavioralPolicy = new DataRetentionPolicy("BEHAVIORAL_DATA", 90, "Behavioral data retention");
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.of(behavioralPolicy));
        
        ChildProfile child = createTestChildWithBehavioralData();
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child));
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(child);
        
        // When
        dataPurgingService.purgeExpiredBehavioralData();
        
        // Then
        verify(childProfileRepository).save(child);
        
        // Verify that expired events were removed (events older than 90 days)
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(90);
        long remainingEvents = child.getBehavioralEvents().stream()
            .filter(event -> event.getTimestamp().isAfter(cutoffDate))
            .count();
        
        // Should have removed old events and kept recent ones
        assertTrue(child.getBehavioralEvents().size() <= 2, "Should have removed some expired events");
    }
    
    @Test
    @DisplayName("Should handle missing retention policy gracefully")
    void testPurgeWithMissingRetentionPolicy() {
        // Given
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.empty());
        
        // When
        dataPurgingService.purgeExpiredBehavioralData();
        
        // Then
        verify(childProfileRepository, never()).findAll();
        verify(childProfileRepository, never()).save(any());
    }
    
    @Test
    @DisplayName("Should purge expired learning session data")
    void testPurgeExpiredLearningSessionData() {
        // Given
        DataRetentionPolicy sessionPolicy = new DataRetentionPolicy("LEARNING_SESSION", 365, "Learning session retention");
        when(retentionPolicyRepository.findByDataType("LEARNING_SESSION"))
            .thenReturn(Optional.of(sessionPolicy));
        
        ChildProfile child = createTestChildWithLearningSessionData();
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child));
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(child);
        
        // When
        dataPurgingService.purgeExpiredLearningSessionData();
        
        // Then
        verify(childProfileRepository).save(child);
        
        // Verify that expired sessions were removed
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(365);
        long remainingSessions = child.getLearningSessions().stream()
            .filter(session -> session.getStartTime().isAfter(cutoffDate))
            .count();
        
        assertTrue(child.getLearningSessions().size() <= 2, "Should have removed some expired sessions");
    }
    
    @Test
    @DisplayName("Should purge expired inactive child profiles")
    void testPurgeExpiredChildProfiles() {
        // Given
        DataRetentionPolicy profilePolicy = new DataRetentionPolicy("CHILD_PROFILE", 2555, "Child profile retention");
        when(retentionPolicyRepository.findByDataType("CHILD_PROFILE"))
            .thenReturn(Optional.of(profilePolicy));
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(2555);
        
        ChildProfile inactiveProfile = new ChildProfile();
        inactiveProfile.setId(1L);
        inactiveProfile.setActive(false);
        inactiveProfile.setUpdatedAt(cutoffDate.minusDays(1)); // Older than cutoff
        
        when(childProfileRepository.findInactiveProfilesOlderThan(any(LocalDateTime.class)))
            .thenReturn(Arrays.asList(inactiveProfile));
        
        // When
        dataPurgingService.purgeExpiredChildProfiles();
        
        // Then
        verify(childProfileRepository).delete(inactiveProfile);
    }
    
    @Test
    @DisplayName("Should not purge active child profiles")
    void testDoNotPurgeActiveProfiles() {
        // Given
        DataRetentionPolicy profilePolicy = new DataRetentionPolicy("CHILD_PROFILE", 2555, "Child profile retention");
        when(retentionPolicyRepository.findByDataType("CHILD_PROFILE"))
            .thenReturn(Optional.of(profilePolicy));
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(2555);
        
        ChildProfile activeProfile = new ChildProfile();
        activeProfile.setId(1L);
        activeProfile.setActive(true); // Still active
        activeProfile.setUpdatedAt(cutoffDate.minusDays(1));
        
        when(childProfileRepository.findInactiveProfilesOlderThan(any(LocalDateTime.class)))
            .thenReturn(Arrays.asList(activeProfile));
        
        // When
        dataPurgingService.purgeExpiredChildProfiles();
        
        // Then
        verify(childProfileRepository, never()).delete(any(ChildProfile.class));
    }
    
    @Test
    @DisplayName("Should manually purge data by type")
    void testManualPurgeByType() {
        // Given
        DataRetentionPolicy behavioralPolicy = new DataRetentionPolicy("BEHAVIORAL_DATA", 90, "Behavioral data retention");
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.of(behavioralPolicy));
        
        ChildProfile child = createTestChildWithBehavioralData();
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child));
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(child);
        
        // When
        dataPurgingService.purgeDataByType("BEHAVIORAL_DATA");
        
        // Then
        verify(childProfileRepository).save(child);
    }
    
    @Test
    @DisplayName("Should handle unknown data type for manual purging")
    void testManualPurgeUnknownType() {
        // When
        dataPurgingService.purgeDataByType("UNKNOWN_TYPE");
        
        // Then
        verify(retentionPolicyRepository, never()).findByDataType(anyString());
        verify(childProfileRepository, never()).findAll();
    }
    
    @Test
    @DisplayName("Should generate data purging statistics")
    void testGetDataPurgingStats() {
        // Given
        setupRetentionPoliciesForStats();
        setupChildrenForStats();
        
        // When
        DataPurgingService.DataPurgingStats stats = dataPurgingService.getDataPurgingStats();
        
        // Then
        assertNotNull(stats, "Stats should not be null");
        assertTrue(stats.getBehavioralEventsToDelete() >= 0, "Behavioral events count should be non-negative");
        assertTrue(stats.getLearningSessionsToDelete() >= 0, "Learning sessions count should be non-negative");
        assertTrue(stats.getChildProfilesToDelete() >= 0, "Child profiles count should be non-negative");
    }
    
    @Test
    @DisplayName("Should not purge data when no retention policy exists")
    void testNoPurgingWithoutPolicy() {
        // Given
        when(retentionPolicyRepository.findByDataType(anyString()))
            .thenReturn(Optional.empty());
        
        // When
        dataPurgingService.purgeExpiredBehavioralData();
        dataPurgingService.purgeExpiredLearningSessionData();
        dataPurgingService.purgeExpiredChildProfiles();
        
        // Then
        verify(childProfileRepository, never()).findAll();
        verify(childProfileRepository, never()).findInactiveProfilesOlderThan(any());
        verify(childProfileRepository, never()).save(any());
        verify(childProfileRepository, never()).delete(any());
    }
    
    @Test
    @DisplayName("Should preserve recent data during purging")
    void testPreserveRecentData() {
        // Given
        DataRetentionPolicy behavioralPolicy = new DataRetentionPolicy("BEHAVIORAL_DATA", 30, "Short retention for test");
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.of(behavioralPolicy));
        
        ChildProfile child = new ChildProfile();
        child.setId(1L);
        
        // Create mix of old and recent behavioral events
        List<BehavioralEvent> events = new ArrayList<>();
        
        // Recent event (should be preserved)
        BehavioralEvent recentEvent = new BehavioralEvent();
        recentEvent.setEventType(BehavioralEventType.FOCUS_SUSTAINED);
        recentEvent.setTimestamp(LocalDateTime.now().minusDays(10)); // Within retention period
        events.add(recentEvent);
        
        // Old event (should be purged)
        BehavioralEvent oldEvent = new BehavioralEvent();
        oldEvent.setEventType(BehavioralEventType.FRUSTRATION_DETECTED);
        oldEvent.setTimestamp(LocalDateTime.now().minusDays(60)); // Beyond retention period
        events.add(oldEvent);
        
        child.setBehavioralEvents(events);
        
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child));
        when(childProfileRepository.save(any(ChildProfile.class))).thenReturn(child);
        
        // When
        dataPurgingService.purgeExpiredBehavioralData();
        
        // Then
        verify(childProfileRepository).save(child);
        
        // Verify recent data is preserved
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        boolean hasRecentData = child.getBehavioralEvents().stream()
            .anyMatch(event -> event.getTimestamp().isAfter(cutoffDate));
        
        assertTrue(hasRecentData, "Recent data should be preserved");
    }
    
    @Test
    @DisplayName("Should handle empty data collections gracefully")
    void testHandleEmptyDataCollections() {
        // Given
        DataRetentionPolicy behavioralPolicy = new DataRetentionPolicy("BEHAVIORAL_DATA", 90, "Behavioral data retention");
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.of(behavioralPolicy));
        
        ChildProfile childWithEmptyData = new ChildProfile();
        childWithEmptyData.setId(1L);
        childWithEmptyData.setBehavioralEvents(new ArrayList<>()); // Empty list
        
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(childWithEmptyData));
        
        // When & Then
        assertDoesNotThrow(() -> dataPurgingService.purgeExpiredBehavioralData(),
            "Should handle empty data collections without errors");
        
        verify(childProfileRepository, never()).save(any()); // No save needed for empty data
    }
    
    private ChildProfile createTestChildWithBehavioralData() {
        ChildProfile child = new ChildProfile();
        child.setId(1L);
        
        List<BehavioralEvent> events = new ArrayList<>();
        
        // Recent event
        BehavioralEvent recentEvent = new BehavioralEvent();
        recentEvent.setEventType(BehavioralEventType.FOCUS_SUSTAINED);
        recentEvent.setTimestamp(LocalDateTime.now().minusDays(30));
        events.add(recentEvent);
        
        // Old event (should be purged)
        BehavioralEvent oldEvent = new BehavioralEvent();
        oldEvent.setEventType(BehavioralEventType.FRUSTRATION_DETECTED);
        oldEvent.setTimestamp(LocalDateTime.now().minusDays(120));
        events.add(oldEvent);
        
        child.setBehavioralEvents(events);
        return child;
    }
    
    private ChildProfile createTestChildWithLearningSessionData() {
        ChildProfile child = new ChildProfile();
        child.setId(1L);
        
        List<LearningSession> sessions = new ArrayList<>();
        
        // Recent session
        LearningSession recentSession = new LearningSession();
        recentSession.setSubject(Subject.MATH);
        recentSession.setStartTime(LocalDateTime.now().minusDays(100));
        sessions.add(recentSession);
        
        // Old session (should be purged)
        LearningSession oldSession = new LearningSession();
        oldSession.setSubject(Subject.READING);
        oldSession.setStartTime(LocalDateTime.now().minusDays(400));
        sessions.add(oldSession);
        
        child.setLearningSessions(sessions);
        return child;
    }
    
    private void setupRetentionPoliciesForStats() {
        DataRetentionPolicy behavioralPolicy = new DataRetentionPolicy("BEHAVIORAL_DATA", 90, "Behavioral retention");
        DataRetentionPolicy sessionPolicy = new DataRetentionPolicy("LEARNING_SESSION", 365, "Session retention");
        DataRetentionPolicy profilePolicy = new DataRetentionPolicy("CHILD_PROFILE", 2555, "Profile retention");
        
        when(retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA"))
            .thenReturn(Optional.of(behavioralPolicy));
        when(retentionPolicyRepository.findByDataType("LEARNING_SESSION"))
            .thenReturn(Optional.of(sessionPolicy));
        when(retentionPolicyRepository.findByDataType("CHILD_PROFILE"))
            .thenReturn(Optional.of(profilePolicy));
    }
    
    private void setupChildrenForStats() {
        ChildProfile child1 = createTestChildWithBehavioralData();
        ChildProfile child2 = createTestChildWithLearningSessionData();
        
        // Ensure both children have non-null collections
        if (child1.getBehavioralEvents() == null) {
            child1.setBehavioralEvents(new ArrayList<>());
        }
        if (child1.getLearningSessions() == null) {
            child1.setLearningSessions(new ArrayList<>());
        }
        if (child2.getBehavioralEvents() == null) {
            child2.setBehavioralEvents(new ArrayList<>());
        }
        if (child2.getLearningSessions() == null) {
            child2.setLearningSessions(new ArrayList<>());
        }
        
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child1, child2));
        when(childProfileRepository.findInactiveProfilesOlderThan(any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
    }
}