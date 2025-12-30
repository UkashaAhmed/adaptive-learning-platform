package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.progress.dto.IEPReport;
import com.adaptivelearning.progress.dto.SubjectProgress;
import com.adaptivelearning.progress.repository.BehavioralEventRepository;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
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
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportGenerationServiceTest {
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private LearningSessionRepository learningSessionRepository;
    
    @Mock
    private BehavioralEventRepository behavioralEventRepository;
    
    @Mock
    private BehavioralAnalysisService behavioralAnalysisService;
    
    @InjectMocks
    private ReportGenerationService reportGenerationService;
    
    private ChildProfile testChild;
    private List<LearningSession> testSessions;
    
    @BeforeEach
    void setUp() {
        testChild = new ChildProfile("Test Child", 8);
        testChild.setId(1L);
        testChild.setLastName("Smith");
        testChild.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        
        // Create test learning sessions with good performance
        LearningSession session1 = new LearningSession(testChild, "session1");
        session1.setSubject(Subject.MATH);
        session1.setDurationMinutes(20);
        session1.setAccuracyPercentage(85.0);
        session1.setEngagementScore(80.0);
        session1.setCompleted(true);
        session1.setTasksCompleted(8);
        session1.setTasksAttempted(10);
        session1.setStartTime(LocalDateTime.now().minusDays(5));
        
        LearningSession session2 = new LearningSession(testChild, "session2");
        session2.setSubject(Subject.READING);
        session2.setDurationMinutes(15);
        session2.setAccuracyPercentage(90.0);
        session2.setEngagementScore(85.0);
        session2.setCompleted(true);
        session2.setTasksCompleted(7);
        session2.setTasksAttempted(8);
        session2.setStartTime(LocalDateTime.now().minusDays(3));
        
        testSessions = Arrays.asList(session1, session2);
        
        // Mock behavioral event repository to return empty list by default (lenient for tests that don't use it)
        lenient().when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
    }
    
    @Test
    void testGenerateIEPReport_Success() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report);
        assertEquals(1L, report.getChildId());
        assertEquals("Test Child Smith", report.getChildName());
        assertEquals(startDate, report.getReportPeriodStart());
        assertEquals(endDate, report.getReportPeriodEnd());
        assertNotNull(report.getGeneratedDate());
        
        // Check subject performance
        assertNotNull(report.getSubjectPerformance());
        assertTrue(report.getSubjectPerformance().containsKey(Subject.MATH));
        assertTrue(report.getSubjectPerformance().containsKey(Subject.READING));
        
        // Check goals achieved
        assertNotNull(report.getGoalsAchieved());
        assertFalse(report.getGoalsAchieved().isEmpty());
        
        // Check accommodations
        assertNotNull(report.getAccommodationsUsed());
        assertTrue(report.getAccommodationsUsed().stream()
            .anyMatch(acc -> acc.contains("ADHD") || acc.contains("break") || acc.contains("timer")));
        
        // Check overall progress
        assertNotNull(report.getOverallProgress());
        assertTrue(report.getOverallProgress().contains("Test Child"));
        assertTrue(report.getOverallProgress().contains("2 learning sessions"));
    }
    
    @Test
    void testGenerateIEPReport_ChildNotFound() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(childProfileRepository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());
        
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            reportGenerationService.generateIEPReport(999L, startDate, endDate);
        });
    }
    
    @Test
    void testGenerateCurriculumAlignedReport_Success() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        String curriculumStandard = "Common Core";
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        var report = reportGenerationService.generateCurriculumAlignedReport(1L, curriculumStandard, startDate, endDate);
        
        // Assert
        assertNotNull(report);
        assertEquals(1L, report.get("childId"));
        assertEquals("Test Child Smith", report.get("childName"));
        assertEquals(curriculumStandard, report.get("curriculumStandard"));
        assertNotNull(report.get("reportPeriod"));
        assertNotNull(report.get("generatedDate"));
        assertNotNull(report.get("curriculumAlignment"));
        assertNotNull(report.get("performanceMetrics"));
        assertNotNull(report.get("learningObjectives"));
        assertNotNull(report.get("curriculumRecommendations"));
    }
    
    @Test
    void testGoalsAchievedIdentification_HighPerformance() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with high performance
        LearningSession highPerfSession1 = new LearningSession(testChild, "high1");
        highPerfSession1.setAccuracyPercentage(95.0);
        highPerfSession1.setEngagementScore(90.0);
        highPerfSession1.setCompleted(true);
        
        LearningSession highPerfSession2 = new LearningSession(testChild, "high2");
        highPerfSession2.setAccuracyPercentage(92.0);
        highPerfSession2.setEngagementScore(88.0);
        highPerfSession2.setCompleted(true);
        
        List<LearningSession> highPerfSessions = Arrays.asList(highPerfSession1, highPerfSession2);
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(highPerfSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getGoalsAchieved());
        assertTrue(report.getGoalsAchieved().stream()
            .anyMatch(goal -> goal.contains("high accuracy") || goal.contains("80%")));
        assertTrue(report.getGoalsAchieved().stream()
            .anyMatch(goal -> goal.contains("engagement")));
        assertTrue(report.getGoalsAchieved().stream()
            .anyMatch(goal -> goal.contains("completion rate")));
    }
    
    @Test
    void testAreasForImprovementIdentification_LowPerformance() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with low performance
        LearningSession lowPerfSession1 = new LearningSession(testChild, "low1");
        lowPerfSession1.setSubject(Subject.MATH);
        lowPerfSession1.setAccuracyPercentage(65.0);
        lowPerfSession1.setDurationMinutes(8); // Short attention span
        lowPerfSession1.setTasksCompleted(3);
        lowPerfSession1.setTasksAttempted(5);
        
        LearningSession lowPerfSession2 = new LearningSession(testChild, "low2");
        lowPerfSession2.setSubject(Subject.MATH);
        lowPerfSession2.setAccuracyPercentage(60.0);
        lowPerfSession2.setDurationMinutes(10);
        lowPerfSession2.setTasksCompleted(2);
        lowPerfSession2.setTasksAttempted(4);
        
        List<LearningSession> lowPerfSessions = Arrays.asList(lowPerfSession1, lowPerfSession2);
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(lowPerfSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getAreasForImprovement());
        assertTrue(report.getAreasForImprovement().stream()
            .anyMatch(area -> area.toLowerCase().contains("math")));
        assertTrue(report.getAreasForImprovement().stream()
            .anyMatch(area -> area.toLowerCase().contains("focus") || area.toLowerCase().contains("attention")));
        assertTrue(report.getAreasForImprovement().stream()
            .anyMatch(area -> area.toLowerCase().contains("task completion") || area.toLowerCase().contains("persistence")));
    }
    
    @Test
    void testGenerateIEPReport_EmptySessionData() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(Arrays.asList());
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report);
        assertEquals(1L, report.getChildId());
        assertNotNull(report.getSubjectPerformance());
        assertTrue(report.getSubjectPerformance().isEmpty());
        assertNotNull(report.getGoalsAchieved());
        assertNotNull(report.getAreasForImprovement());
        assertNotNull(report.getAccommodationsUsed());
        assertNotNull(report.getBehavioralObservations());
        assertNotNull(report.getRecommendedStrategies());
        assertNotNull(report.getAssessmentResults());
        assertNotNull(report.getOverallProgress());
    }
    
    @Test
    void testAccommodationsIdentification_MultipleNeurodivergences() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Set up child with multiple neurodivergences
        testChild.setNeurodivergences(Set.of(
            Neurodivergence.ADHD, 
            Neurodivergence.AUTISM, 
            Neurodivergence.DYSLEXIA
        ));
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getAccommodationsUsed());
        assertTrue(report.getAccommodationsUsed().size() >= 6); // Should have accommodations for all three conditions
        
        // Check for ADHD accommodations
        assertTrue(report.getAccommodationsUsed().stream()
            .anyMatch(acc -> acc.toLowerCase().contains("break") || acc.toLowerCase().contains("timer")));
        
        // Check for Autism accommodations
        assertTrue(report.getAccommodationsUsed().stream()
            .anyMatch(acc -> acc.toLowerCase().contains("routine") || acc.toLowerCase().contains("visual")));
        
        // Check for Dyslexia accommodations
        assertTrue(report.getAccommodationsUsed().stream()
            .anyMatch(acc -> acc.toLowerCase().contains("multi-sensory") || acc.toLowerCase().contains("reading")));
    }
    
    @Test
    void testRecommendedStrategies_WithBehavioralAdaptations() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create behavioral events with adaptations
        BehavioralEvent adaptationEvent1 = new BehavioralEvent(testChild, BehavioralEventType.FOCUS_SUSTAINED);
        adaptationEvent1.setAdaptationTriggered(true);
        adaptationEvent1.setAdaptationType("difficulty_adjustment");
        
        BehavioralEvent adaptationEvent2 = new BehavioralEvent(testChild, BehavioralEventType.SUCCESS_CELEBRATION);
        adaptationEvent2.setAdaptationTriggered(true);
        adaptationEvent2.setAdaptationType("sensory_modification");
        
        BehavioralEvent adaptationEvent3 = new BehavioralEvent(testChild, BehavioralEventType.DISTRACTION_DETECTED);
        adaptationEvent3.setAdaptationTriggered(true);
        adaptationEvent3.setAdaptationType("break_suggestion");
        
        List<BehavioralEvent> adaptationEvents = Arrays.asList(adaptationEvent1, adaptationEvent2, adaptationEvent3);
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        when(behavioralEventRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(adaptationEvents);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getRecommendedStrategies());
        
        // Should include general adaptation monitoring strategy
        assertTrue(report.getRecommendedStrategies().stream()
            .anyMatch(strategy -> strategy.toLowerCase().contains("adaptive") || strategy.toLowerCase().contains("monitoring")));
        
        // Should include specific adaptation type strategies
        assertTrue(report.getRecommendedStrategies().stream()
            .anyMatch(strategy -> strategy.toLowerCase().contains("difficulty")));
        assertTrue(report.getRecommendedStrategies().stream()
            .anyMatch(strategy -> strategy.toLowerCase().contains("sensory")));
        assertTrue(report.getRecommendedStrategies().stream()
            .anyMatch(strategy -> strategy.toLowerCase().contains("break")));
    }
    
    @Test
    void testAssessmentResults_PerformanceLevels() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions with excellent performance
        LearningSession excellentSession1 = new LearningSession(testChild, "excellent1");
        excellentSession1.setAccuracyPercentage(95.0);
        excellentSession1.setEngagementScore(90.0);
        
        LearningSession excellentSession2 = new LearningSession(testChild, "excellent2");
        excellentSession2.setAccuracyPercentage(92.0);
        excellentSession2.setEngagementScore(88.0);
        
        List<LearningSession> excellentSessions = Arrays.asList(excellentSession1, excellentSession2);
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(excellentSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getAssessmentResults());
        assertTrue(report.getAssessmentResults().containsKey("Overall Performance"));
        assertTrue(report.getAssessmentResults().containsKey("Engagement Level"));
        
        String overallPerformance = report.getAssessmentResults().get("Overall Performance");
        assertTrue(overallPerformance.contains("Excellent"));
        
        String engagementLevel = report.getAssessmentResults().get("Engagement Level");
        assertTrue(engagementLevel.contains("Highly Engaged"));
    }
    
    @Test
    void testSubjectPerformanceCalculation_MultipleSubjects() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Create sessions for multiple subjects
        LearningSession mathSession1 = new LearningSession(testChild, "math1");
        mathSession1.setSubject(Subject.MATH);
        mathSession1.setAccuracyPercentage(85.0);
        mathSession1.setDurationMinutes(20);
        mathSession1.setTasksCompleted(8);
        mathSession1.setTasksAttempted(10);
        
        LearningSession mathSession2 = new LearningSession(testChild, "math2");
        mathSession2.setSubject(Subject.MATH);
        mathSession2.setAccuracyPercentage(90.0);
        mathSession2.setDurationMinutes(25);
        mathSession2.setTasksCompleted(9);
        mathSession2.setTasksAttempted(10);
        
        LearningSession readingSession = new LearningSession(testChild, "reading1");
        readingSession.setSubject(Subject.READING);
        readingSession.setAccuracyPercentage(80.0);
        readingSession.setDurationMinutes(15);
        readingSession.setTasksCompleted(6);
        readingSession.setTasksAttempted(8);
        
        List<LearningSession> multiSubjectSessions = Arrays.asList(mathSession1, mathSession2, readingSession);
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(multiSubjectSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getSubjectPerformance());
        assertTrue(report.getSubjectPerformance().containsKey(Subject.MATH));
        assertTrue(report.getSubjectPerformance().containsKey(Subject.READING));
        
        // Check MATH performance
        SubjectProgress mathProgress = report.getSubjectPerformance().get(Subject.MATH);
        assertEquals(2, mathProgress.getSessionsCompleted());
        assertEquals(45, mathProgress.getTimeSpentMinutes()); // 20 + 25
        // Check that math accuracy is reasonable (should be average of 85 and 90)
        assertTrue(mathProgress.getAccuracyPercentage() >= 85.0);
        assertTrue(mathProgress.getAccuracyPercentage() <= 90.0);
        assertEquals(17, mathProgress.getTasksCompleted()); // 8 + 9
        assertEquals(20, mathProgress.getTotalTasks()); // 10 + 10
        
        // Check READING performance
        SubjectProgress readingProgress = report.getSubjectPerformance().get(Subject.READING);
        assertEquals(1, readingProgress.getSessionsCompleted());
        assertEquals(15, readingProgress.getTimeSpentMinutes());
        // Check that reading accuracy is reasonable
        assertTrue(readingProgress.getAccuracyPercentage() >= 75.0);
        assertTrue(readingProgress.getAccuracyPercentage() <= 85.0);
        assertEquals(6, readingProgress.getTasksCompleted());
        assertEquals(8, readingProgress.getTotalTasks());
    }
    
    @Test
    void testOverallProgressSummary_ComprehensiveData() {
        // Arrange
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(childProfileRepository.findByIdAndActiveTrue(1L)).thenReturn(Optional.of(testChild));
        when(learningSessionRepository.findByChildIdAndDateRange(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(testSessions);
        
        // Act
        IEPReport report = reportGenerationService.generateIEPReport(1L, startDate, endDate);
        
        // Assert
        assertNotNull(report.getOverallProgress());
        String progressSummary = report.getOverallProgress();
        
        // Should contain child name
        assertTrue(progressSummary.contains("Test Child"));
        
        // Should contain session count
        assertTrue(progressSummary.contains("2 learning sessions"));
        
        // Should contain accuracy information
        assertTrue(progressSummary.contains("accuracy"));
        
        // Should contain completion rate
        assertTrue(progressSummary.contains("completion rate"));
        
        // Should mention neurodivergence accommodations
        assertTrue(progressSummary.toLowerCase().contains("adhd") || progressSummary.toLowerCase().contains("accommodations"));
    }
}