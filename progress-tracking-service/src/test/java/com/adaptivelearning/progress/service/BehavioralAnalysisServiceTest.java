package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.adaptivelearning.progress.dto.BehavioralAnalysis;
import com.adaptivelearning.progress.repository.BehavioralEventRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BehavioralAnalysisServiceTest {
    
    @Mock
    private BehavioralEventRepository behavioralEventRepository;
    
    @Mock
    private LearningSessionRepository learningSessionRepository;
    
    @InjectMocks
    private BehavioralAnalysisService behavioralAnalysisService;
    
    private ChildProfile testChild;
    private List<BehavioralEvent> testEvents;
    private List<LearningSession> testSessions;
    
    @BeforeEach
    void setUp() {
        testChild = new ChildProfile("Test Child", 8);
        testChild.setId(1L);
        
        // Create test behavioral events
        BehavioralEvent event1 = new BehavioralEvent(testChild, BehavioralEventType.FOCUS_SUSTAINED);
        BehavioralEvent event2 = new BehavioralEvent(testChild, BehavioralEventType.DISTRACTION_DETECTED);
        BehavioralEvent event3 = new BehavioralEvent(testChild, BehavioralEventType.SUCCESS_CELEBRATION);
        
        testEvents = Arrays.asList(event1, event2, event3);
        
        // Create test learning sessions
        LearningSession session1 = new LearningSession(testChild, "session1");
        session1.setDurationMinutes(20);
        session1.setEngagementScore(80.0);
        session1.setFocusScore(75.0);
        session1.setStartTime(LocalDateTime.now().minusHours(2));
        
        LearningSession session2 = new LearningSession(testChild, "session2");
        session2.setDurationMinutes(15);
        session2.setEngagementScore(85.0);
        session2.setFocusScore(80.0);
        session2.setStartTime(LocalDateTime.now().minusHours(1));
        
        testSessions = Arrays.asList(session1, session2);
    }
    
    @Test
    void testAnalyzeBehavioralPatterns_Success() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testEvents);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis);
        assertEquals(1L, analysis.getChildId());
        assertNotNull(analysis.getEventFrequency());
        assertNotNull(analysis.getIdentifiedPatterns());
        assertNotNull(analysis.getRecommendations());
        assertNotNull(analysis.getOverallEngagementTrend());
        assertNotNull(analysis.getAttentionSpanTrend());
        assertNotNull(analysis.getFrustrationLevel());
        
        // Check that event frequency contains our test events
        assertTrue(analysis.getEventFrequency().containsKey(BehavioralEventType.FOCUS_SUSTAINED));
        assertTrue(analysis.getEventFrequency().containsKey(BehavioralEventType.DISTRACTION_DETECTED));
        assertTrue(analysis.getEventFrequency().containsKey(BehavioralEventType.SUCCESS_CELEBRATION));
    }
    
    @Test
    void testDetectAttentionPatterns_Success() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        var patterns = behavioralAnalysisService.detectAttentionPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(patterns);
        // Should have at least one pattern based on our test sessions
        assertFalse(patterns.isEmpty());
        
        // Check that patterns have required fields
        for (var pattern : patterns) {
            assertNotNull(pattern.getTimeOfDay());
            assertNotNull(pattern.getSessionCount());
            assertTrue(pattern.getSessionCount() > 0);
        }
    }
    
    @Test
    void testCalculateEngagementTrend_PositiveTrend() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with improving engagement
        LearningSession earlySession = new LearningSession(testChild, "early");
        earlySession.setEngagementScore(70.0);
        earlySession.setStartTime(LocalDateTime.now().minusDays(5));
        
        LearningSession laterSession = new LearningSession(testChild, "later");
        laterSession.setEngagementScore(90.0);
        laterSession.setStartTime(LocalDateTime.now().minusDays(1));
        
        List<LearningSession> improvingSessions = Arrays.asList(earlySession, laterSession);
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testEvents);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(improvingSessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis.getOverallEngagementTrend());
        assertTrue(analysis.getOverallEngagementTrend() > 0, "Should show positive engagement trend");
    }
    
    @Test
    void testFrustrationLevelCalculation() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create events with frustration
        BehavioralEvent frustrationEvent = new BehavioralEvent(testChild, BehavioralEventType.FRUSTRATION_DETECTED);
        List<BehavioralEvent> eventsWithFrustration = Arrays.asList(
            new BehavioralEvent(testChild, BehavioralEventType.FOCUS_SUSTAINED),
            frustrationEvent,
            new BehavioralEvent(testChild, BehavioralEventType.SUCCESS_CELEBRATION)
        );
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(eventsWithFrustration);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis.getFrustrationLevel());
        assertTrue(analysis.getFrustrationLevel() > 0, "Should detect frustration");
        assertEquals(33.33, analysis.getFrustrationLevel(), 1.0); // 1 out of 3 events
    }
    
    @Test
    void testAnalyzeBehavioralPatterns_EmptyData() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis);
        assertEquals(1L, analysis.getChildId());
        assertNotNull(analysis.getEventFrequency());
        assertTrue(analysis.getEventFrequency().isEmpty());
        assertNotNull(analysis.getIdentifiedPatterns());
        assertNotNull(analysis.getRecommendations());
        assertEquals(0.0, analysis.getOverallEngagementTrend());
        assertEquals(0.0, analysis.getAttentionSpanTrend());
        assertEquals(0.0, analysis.getFrustrationLevel());
    }
    
    @Test
    void testDetectAttentionPatterns_EmptyData() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
        
        // Act
        var patterns = behavioralAnalysisService.detectAttentionPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(patterns);
        assertTrue(patterns.isEmpty());
    }
    
    @Test
    void testRecommendationGeneration_LowAccuracy() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with low accuracy
        LearningSession lowAccuracySession1 = new LearningSession(testChild, "low1");
        lowAccuracySession1.setAccuracyPercentage(60.0);
        lowAccuracySession1.setDurationMinutes(25);
        
        LearningSession lowAccuracySession2 = new LearningSession(testChild, "low2");
        lowAccuracySession2.setAccuracyPercentage(65.0);
        lowAccuracySession2.setDurationMinutes(30);
        
        List<LearningSession> lowAccuracySessions = Arrays.asList(lowAccuracySession1, lowAccuracySession2);
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testEvents);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(lowAccuracySessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis.getRecommendations());
        assertTrue(analysis.getRecommendations().stream()
            .anyMatch(rec -> rec.toLowerCase().contains("difficulty") || rec.toLowerCase().contains("easier")));
    }
    
    @Test
    void testRecommendationGeneration_ShortSessions() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create short duration sessions
        LearningSession shortSession1 = new LearningSession(testChild, "short1");
        shortSession1.setDurationMinutes(8);
        shortSession1.setAccuracyPercentage(80.0);
        
        LearningSession shortSession2 = new LearningSession(testChild, "short2");
        shortSession2.setDurationMinutes(12);
        shortSession2.setAccuracyPercentage(85.0);
        
        List<LearningSession> shortSessions = Arrays.asList(shortSession1, shortSession2);
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testEvents);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(shortSessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis.getRecommendations());
        assertTrue(analysis.getRecommendations().stream()
            .anyMatch(rec -> rec.toLowerCase().contains("shorter") && rec.toLowerCase().contains("break")));
    }
    
    @Test
    void testAttentionSpanTrend_ImprovingTrend() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with improving duration
        LearningSession earlySession = new LearningSession(testChild, "early");
        earlySession.setDurationMinutes(10);
        earlySession.setStartTime(LocalDateTime.now().minusDays(5));
        
        LearningSession laterSession = new LearningSession(testChild, "later");
        laterSession.setDurationMinutes(25);
        laterSession.setStartTime(LocalDateTime.now().minusDays(1));
        
        List<LearningSession> improvingSessions = Arrays.asList(earlySession, laterSession);
        
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testEvents);
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(improvingSessions);
        
        // Act
        BehavioralAnalysis analysis = behavioralAnalysisService.analyzeBehavioralPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(analysis.getAttentionSpanTrend());
        assertTrue(analysis.getAttentionSpanTrend() > 0, "Should show positive attention span trend");
    }
    
    @Test
    void testTimeOfDayCategorization() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(7);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions at different times of day
        LearningSession morningSession = new LearningSession(testChild, "morning");
        morningSession.setStartTime(LocalDateTime.now().withHour(9).withMinute(0));
        morningSession.setDurationMinutes(20);
        morningSession.setFocusScore(85.0);
        
        LearningSession afternoonSession = new LearningSession(testChild, "afternoon");
        afternoonSession.setStartTime(LocalDateTime.now().withHour(14).withMinute(0));
        afternoonSession.setDurationMinutes(15);
        afternoonSession.setFocusScore(75.0);
        
        LearningSession eveningSession = new LearningSession(testChild, "evening");
        eveningSession.setStartTime(LocalDateTime.now().withHour(19).withMinute(0));
        eveningSession.setDurationMinutes(10);
        eveningSession.setFocusScore(65.0);
        
        List<LearningSession> timeVariedSessions = Arrays.asList(morningSession, afternoonSession, eveningSession);
        
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(timeVariedSessions);
        
        // Act
        var patterns = behavioralAnalysisService.detectAttentionPatterns(1L, startDate, endDate);
        
        // Assert
        assertNotNull(patterns);
        assertEquals(3, patterns.size()); // Should have morning, afternoon, and evening patterns
        
        // Patterns should be sorted by focus score (highest first)
        assertTrue(patterns.get(0).getFocusScore() >= patterns.get(1).getFocusScore());
        assertTrue(patterns.get(1).getFocusScore() >= patterns.get(2).getFocusScore());
        
        // Check that all time periods are represented
        Set<String> timeOfDayValues = patterns.stream()
            .map(p -> p.getTimeOfDay())
            .collect(Collectors.toSet());
        assertTrue(timeOfDayValues.contains("MORNING"));
        assertTrue(timeOfDayValues.contains("AFTERNOON"));
        assertTrue(timeOfDayValues.contains("EVENING"));
    }
}