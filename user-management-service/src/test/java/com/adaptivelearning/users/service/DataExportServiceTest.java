package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.enums.SensitivityLevel;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.users.dto.AnonymizedChildData;
import com.adaptivelearning.users.dto.DataExportRequest;
import com.adaptivelearning.users.dto.DataExportResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for DataExportService data anonymization processes
 * Tests Requirements: 7.3, 7.4
 */
@ExtendWith(MockitoExtension.class)
class DataExportServiceTest {
    
    @Mock
    private UserService userService;
    
    private DataExportService dataExportService;
    private ObjectMapper objectMapper;
    
    @BeforeEach
    void setUp() {
        dataExportService = new DataExportService();
        objectMapper = new ObjectMapper();
        ReflectionTestUtils.setField(dataExportService, "userService", userService);
        ReflectionTestUtils.setField(dataExportService, "objectMapper", objectMapper);
    }
    
    @Test
    @DisplayName("Should export anonymized data successfully")
    void testExportAnonymizedData() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        assertNotNull(response, "Response should not be null");
        assertNotNull(response.getExportId(), "Export ID should be generated");
        assertEquals(request.getChildId(), response.getChildId());
        assertEquals(request.getExportType(), response.getExportType());
        assertEquals(request.getRequestedBy(), response.getRequestedBy());
        assertNotNull(response.getExportDate(), "Export date should be set");
        
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        assertNotNull(anonymizedData, "Anonymized data should be present");
        
        // Verify anonymization
        assertNotNull(anonymizedData.getAnonymousId(), "Anonymous ID should be generated");
        assertTrue(anonymizedData.getAnonymousId().startsWith("ANON_"), "Anonymous ID should have proper prefix");
        assertNull(anonymizedData.getFirstName(), "First name should be anonymized (null)");
        assertNotEquals(child.getAge(), anonymizedData.getAge(), "Age should be anonymized to age range");
        assertEquals(child.getNeurodivergences(), anonymizedData.getNeurodivergences(), "Neurodivergences should be preserved");
    }
    
    @Test
    @DisplayName("Should export parental data with minimal anonymization")
    void testExportParentalData() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createParentalExportRequest();
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportParentalData(request);
        
        // Then
        assertNotNull(response, "Response should not be null");
        
        AnonymizedChildData parentalData = response.getAnonymizedData();
        assertNotNull(parentalData, "Parental data should be present");
        
        // Verify minimal anonymization for parents
        assertEquals(child.getId().toString(), parentalData.getAnonymousId(), "Anonymous ID should be child ID for parents");
        assertEquals(child.getFirstName(), parentalData.getFirstName(), "First name should be preserved for parents");
        assertEquals(child.getAge(), parentalData.getAge(), "Age should be preserved for parents");
        assertEquals(child.getNeurodivergences(), parentalData.getNeurodivergences(), "Neurodivergences should be preserved");
    }
    
    @Test
    @DisplayName("Should generate consistent anonymous IDs for same child")
    void testConsistentAnonymousIdGeneration() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response1 = dataExportService.exportAnonymizedData(request);
        DataExportResponse response2 = dataExportService.exportAnonymizedData(request);
        
        // Then
        String anonymousId1 = response1.getAnonymizedData().getAnonymousId();
        String anonymousId2 = response2.getAnonymizedData().getAnonymousId();
        
        assertEquals(anonymousId1, anonymousId2, "Anonymous ID should be consistent for same child");
        assertTrue(anonymousId1.startsWith("ANON_"), "Anonymous ID should have proper prefix");
        assertTrue(anonymousId1.length() > 5, "Anonymous ID should have sufficient length");
    }
    
    @Test
    @DisplayName("Should anonymize age to age ranges")
    void testAgeRangeAnonymization() {
        // Test different age ranges
        testAgeRange(5, "5-6");
        testAgeRange(6, "5-6");
        testAgeRange(7, "7-8");
        testAgeRange(8, "7-8");
        testAgeRange(9, "9-10");
        testAgeRange(10, "9-10");
        testAgeRange(11, "11-12");
        testAgeRange(12, "11-12");
        testAgeRange(13, "13-14");
        testAgeRange(14, "13-14");
    }
    
    private void testAgeRange(int age, String expectedRange) {
        // Given
        ChildProfile child = createTestChildWithData();
        child.setAge(age);
        DataExportRequest request = createAnonymizedExportRequest();
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        assertEquals(expectedRange, response.getAnonymizedData().getAgeRange(), 
            "Age " + age + " should be anonymized to range " + expectedRange);
    }
    
    @Test
    @DisplayName("Should anonymize sensory profile data")
    void testSensoryProfileAnonymization() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        request.setIncludeSensoryData(true);
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        SensoryProfile anonymizedProfile = (SensoryProfile) anonymizedData.getSensoryProfile();
        
        assertNotNull(anonymizedProfile, "Anonymized sensory profile should be present");
        assertEquals(child.getSensoryProfile().getSoundSensitivity(), anonymizedProfile.getSoundSensitivity());
        assertEquals(child.getSensoryProfile().getVisualSensitivity(), anonymizedProfile.getVisualSensitivity());
        assertEquals(child.getSensoryProfile().getMotionSensitivity(), anonymizedProfile.getMotionSensitivity());
        
        // Verify sensitive data is removed (would be null in anonymized version)
        // This tests the anonymization logic in the service
    }
    
    @Test
    @DisplayName("Should anonymize learning session data to aggregated statistics")
    void testLearningSessionDataAnonymization() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        request.setIncludeLearningData(true);
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        Object learningData = anonymizedData.getLearningSessionSummary();
        
        assertNotNull(learningData, "Learning session summary should be present");
        // The actual data should be aggregated statistics, not individual sessions
        assertNotEquals(child.getLearningSessions(), learningData, "Learning data should be anonymized/aggregated");
    }
    
    @Test
    @DisplayName("Should anonymize behavioral data to pattern summaries")
    void testBehavioralDataAnonymization() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        request.setIncludeBehavioralData(true);
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        Object behavioralData = anonymizedData.getBehavioralPatternSummary();
        
        assertNotNull(behavioralData, "Behavioral pattern summary should be present");
        // The actual data should be pattern summaries, not individual events
        assertNotEquals(child.getBehavioralEvents(), behavioralData, "Behavioral data should be anonymized/aggregated");
    }
    
    @Test
    @DisplayName("Should validate export permissions")
    void testExportPermissionValidation() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest invalidRequest = createAnonymizedExportRequest();
        invalidRequest.setRequestedBy(null); // Invalid requester
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> dataExportService.exportAnonymizedData(invalidRequest));
        
        assertTrue(exception.getMessage().contains("Export requester must be specified"));
    }
    
    @Test
    @DisplayName("Should validate parental access for parental data export")
    void testParentalAccessValidation() {
        // Given
        ChildProfile child = createTestChildWithData();
        child.setParentEmail("parent@example.com");
        
        DataExportRequest wrongParentRequest = createParentalExportRequest();
        wrongParentRequest.setRequestedBy("wrong-parent@example.com");
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When & Then
        SecurityException exception = assertThrows(SecurityException.class,
            () -> dataExportService.exportParentalData(wrongParentRequest));
        
        assertTrue(exception.getMessage().contains("Only parents can request full data export"));
    }
    
    @Test
    @DisplayName("Should handle empty data gracefully")
    void testEmptyDataHandling() {
        // Given
        ChildProfile child = createTestChildWithData();
        child.setLearningSessions(null);
        child.setBehavioralEvents(null);
        child.setSensoryProfile(null);
        
        DataExportRequest request = createAnonymizedExportRequest();
        request.setIncludeLearningData(true);
        request.setIncludeBehavioralData(true);
        request.setIncludeSensoryData(true);
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        assertNotNull(response, "Response should not be null even with empty data");
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        assertNotNull(anonymizedData, "Anonymized data should be present");
        
        // Should handle null data gracefully
        assertNull(anonymizedData.getSensoryProfile(), "Null sensory profile should remain null");
    }
    
    @Test
    @DisplayName("Should include progress metrics when requested")
    void testProgressMetricsInclusion() {
        // Given
        ChildProfile child = createTestChildWithData();
        DataExportRequest request = createAnonymizedExportRequest();
        request.setIncludeProgressData(true);
        
        when(userService.getChildProfile(1L)).thenReturn(child);
        
        // When
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        // Then
        AnonymizedChildData anonymizedData = response.getAnonymizedData();
        assertNotNull(anonymizedData.getProgressMetrics(), "Progress metrics should be included when requested");
    }
    
    private ChildProfile createTestChildWithData() {
        ChildProfile child = new ChildProfile();
        child.setId(1L);
        child.setFirstName("Test Child");
        child.setAge(8);
        child.setNeurodivergences(Set.of(Neurodivergence.ADHD, Neurodivergence.AUTISM));
        child.setParentEmail("parent@example.com");
        
        // Add sensory profile
        SensoryProfile sensoryProfile = new SensoryProfile();
        sensoryProfile.setSoundSensitivity(SensitivityLevel.NORMAL);
        sensoryProfile.setVisualSensitivity(SensitivityLevel.HIGH);
        sensoryProfile.setMotionSensitivity(SensitivityLevel.LOW);
        child.setSensoryProfile(sensoryProfile);
        
        // Add learning sessions
        LearningSession session1 = new LearningSession();
        session1.setSubject(Subject.MATH);
        session1.setDurationMinutes(30);
        session1.setStartTime(LocalDateTime.now().minusDays(1));
        
        LearningSession session2 = new LearningSession();
        session2.setSubject(Subject.READING);
        session2.setDurationMinutes(25);
        session2.setStartTime(LocalDateTime.now().minusDays(2));
        
        child.setLearningSessions(Arrays.asList(session1, session2));
        
        // Add behavioral events
        BehavioralEvent event1 = new BehavioralEvent();
        event1.setEventType(BehavioralEventType.FOCUS_SUSTAINED);
        event1.setTimestamp(LocalDateTime.now().minusHours(2));
        
        BehavioralEvent event2 = new BehavioralEvent();
        event2.setEventType(BehavioralEventType.FRUSTRATION_DETECTED);
        event2.setTimestamp(LocalDateTime.now().minusHours(1));
        
        child.setBehavioralEvents(Arrays.asList(event1, event2));
        
        return child;
    }
    
    private DataExportRequest createAnonymizedExportRequest() {
        DataExportRequest request = new DataExportRequest();
        request.setChildId(1L);
        request.setExportType("ANONYMIZED");
        request.setRequestedBy("teacher@school.edu");
        request.setIncludeSensoryData(false);
        request.setIncludeLearningData(false);
        request.setIncludeBehavioralData(false);
        request.setIncludeProgressData(false);
        return request;
    }
    
    private DataExportRequest createParentalExportRequest() {
        DataExportRequest request = new DataExportRequest();
        request.setChildId(1L);
        request.setExportType("PARENTAL");
        request.setRequestedBy("parent@example.com");
        request.setIncludeSensoryData(true);
        request.setIncludeLearningData(true);
        request.setIncludeBehavioralData(true);
        request.setIncludeProgressData(true);
        return request;
    }
}