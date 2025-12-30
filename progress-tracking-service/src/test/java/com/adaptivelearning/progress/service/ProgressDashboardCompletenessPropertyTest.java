package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.*;
import com.adaptivelearning.progress.dto.AttentionPattern;
import com.adaptivelearning.progress.dto.LearningMilestone;
import com.adaptivelearning.progress.dto.ProgressDashboard;
import com.adaptivelearning.progress.dto.SubjectProgress;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeTry;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for progress dashboard completeness
 * Feature: adaptive-learning-platform, Property 6: Progress Dashboard Completeness
 * 
 * Tests that for any progress dashboard access, the system displays all required metrics 
 * including learning achievements, time spent, skill development, and visual attention graphs.
 * 
 * Validates: Requirements 3.1, 3.4
 */
class ProgressDashboardCompletenessPropertyTest {

    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private LearningSessionRepository learningSessionRepository;
    
    @Mock
    private BehavioralAnalysisService behavioralAnalysisService;
    
    private ProgressService progressService;

    @BeforeTry
    void setUp() {
        MockitoAnnotations.openMocks(this);
        progressService = new ProgressService();
        // Use reflection to inject mocked dependencies
        try {
            var childRepoField = ProgressService.class.getDeclaredField("childProfileRepository");
            childRepoField.setAccessible(true);
            childRepoField.set(progressService, childProfileRepository);
            
            var sessionRepoField = ProgressService.class.getDeclaredField("learningSessionRepository");
            sessionRepoField.setAccessible(true);
            sessionRepoField.set(progressService, learningSessionRepository);
            
            var behavioralServiceField = ProgressService.class.getDeclaredField("behavioralAnalysisService");
            behavioralServiceField.setAccessible(true);
            behavioralServiceField.set(progressService, behavioralAnalysisService);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject dependencies", e);
        }
    }

    /**
     * Property 6: Progress Dashboard Completeness
     * 
     * For any progress dashboard access, the system should display all required metrics 
     * including learning achievements, time spent, skill development, and visual attention graphs.
     * 
     * This property tests that:
     * 1. All required dashboard metrics are present (Requirements 3.1)
     * 2. Learning achievements are properly calculated and displayed
     * 3. Time spent metrics are accurate and complete
     * 4. Skill development metrics are included
     * 5. Visual attention patterns are provided (Requirements 3.4)
     * 6. All metrics are within valid ranges and properly formatted
     */
    @Property(tries = 100)
    void progressDashboardCompletenessProperty(
            @ForAll("validChildProfiles") ChildProfile child,
            @ForAll("completedLearningSessions") List<LearningSession> sessions,
            @ForAll("attentionPatterns") List<AttentionPattern> attentionPatterns) {
        
        // Setup mocks for this test iteration
        when(childProfileRepository.findByIdAndActiveTrue(child.getId()))
            .thenReturn(Optional.of(child));
        when(learningSessionRepository.findByChildIdAndCompletedTrueOrderByStartTimeDesc(child.getId()))
            .thenReturn(sessions);
        when(behavioralAnalysisService.detectAttentionPatterns(anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
            .thenReturn(attentionPatterns);
        
        // Generate progress dashboard
        ProgressDashboard dashboard = progressService.generateProgressDashboard(child.getId());
        
        // Verify dashboard completeness (Requirements 3.1)
        assertThat(dashboard).isNotNull();
        assertThat(dashboard.getChildId()).isEqualTo(child.getId());
        assertThat(dashboard.getChildName()).isNotNull().isNotEmpty();
        
        // Verify learning achievements are displayed (Requirements 3.1)
        verifyLearningAchievements(dashboard, sessions);
        
        // Verify time spent metrics are complete (Requirements 3.1)
        verifyTimeSpentMetrics(dashboard, sessions);
        
        // Verify skill development metrics are included (Requirements 3.1)
        verifySkillDevelopmentMetrics(dashboard);
        
        // Verify visual attention patterns are provided (Requirements 3.4)
        verifyAttentionPatterns(dashboard, attentionPatterns);
        
        // Verify subject progress completeness
        verifySubjectProgressCompleteness(dashboard, sessions);
        
        // Verify milestone completeness
        verifyMilestoneCompleteness(dashboard);
        
        // Verify all metrics are within valid ranges
        verifyMetricValidRanges(dashboard);
    }

    private void verifyLearningAchievements(ProgressDashboard dashboard, List<LearningSession> sessions) {
        // Requirements 3.1: Display learning achievements
        assertThat(dashboard.getTotalSessionsCompleted())
            .describedAs("Total sessions completed should be displayed")
            .isNotNull()
            .isEqualTo(sessions.size());
        
        // Verify accuracy metrics are present when sessions have accuracy data
        List<LearningSession> sessionsWithAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .collect(Collectors.toList());
        
        if (!sessionsWithAccuracy.isEmpty()) {
            assertThat(dashboard.getOverallAccuracyPercentage())
                .describedAs("Overall accuracy percentage should be displayed when accuracy data exists")
                .isNotNull()
                .isBetween(0.0, 100.0);
        }
        
        // Verify engagement metrics are present when sessions have engagement data
        List<LearningSession> sessionsWithEngagement = sessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .collect(Collectors.toList());
        
        if (!sessionsWithEngagement.isEmpty()) {
            assertThat(dashboard.getAverageEngagementScore())
                .describedAs("Average engagement score should be displayed when engagement data exists")
                .isNotNull()
                .isBetween(0.0, 100.0);
        }
        
        // Verify focus metrics are present when sessions have focus data
        List<LearningSession> sessionsWithFocus = sessions.stream()
            .filter(s -> s.getFocusScore() != null)
            .collect(Collectors.toList());
        
        if (!sessionsWithFocus.isEmpty()) {
            assertThat(dashboard.getAverageFocusScore())
                .describedAs("Average focus score should be displayed when focus data exists")
                .isNotNull()
                .isBetween(0.0, 100.0);
        }
    }

    private void verifyTimeSpentMetrics(ProgressDashboard dashboard, List<LearningSession> sessions) {
        // Requirements 3.1: Display time spent metrics
        assertThat(dashboard.getTotalTimeSpentMinutes())
            .describedAs("Total time spent should be displayed")
            .isNotNull()
            .isGreaterThanOrEqualTo(0);
        
        // Calculate expected total time from sessions
        int expectedTotalTime = sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .sum();
        
        assertThat(dashboard.getTotalTimeSpentMinutes())
            .describedAs("Total time spent should match sum of session durations")
            .isEqualTo(expectedTotalTime);
        
        // Verify last session date is present when sessions exist
        if (!sessions.isEmpty()) {
            assertThat(dashboard.getLastSessionDate())
                .describedAs("Last session date should be displayed when sessions exist")
                .isNotNull();
        }
        
        // Verify streak days is present
        assertThat(dashboard.getStreakDays())
            .describedAs("Streak days should be displayed")
            .isNotNull()
            .isGreaterThanOrEqualTo(0);
    }

    private void verifySkillDevelopmentMetrics(ProgressDashboard dashboard) {
        // Requirements 3.1: Display skill development metrics
        assertThat(dashboard.getSkillDevelopmentMetrics())
            .describedAs("Skill development metrics should be displayed")
            .isNotNull();
        
        Map<String, Double> skillMetrics = dashboard.getSkillDevelopmentMetrics();
        
        // Verify all skill metrics are within valid ranges
        for (Map.Entry<String, Double> entry : skillMetrics.entrySet()) {
            assertThat(entry.getValue())
                .describedAs("Skill metric '%s' should be within valid range", entry.getKey())
                .isBetween(0.0, 100.0);
        }
        
        // Verify expected skill categories are present (when data is available)
        if (!skillMetrics.isEmpty()) {
            // At least one skill development metric should be present
            assertThat(skillMetrics.size())
                .describedAs("At least one skill development metric should be present")
                .isGreaterThan(0);
        }
    }

    private void verifyAttentionPatterns(ProgressDashboard dashboard, List<AttentionPattern> expectedPatterns) {
        // Requirements 3.4: Provide visual graphs showing focus duration and optimal learning times
        assertThat(dashboard.getAttentionPatterns())
            .describedAs("Attention patterns should be displayed for visual graphs")
            .isNotNull()
            .isEqualTo(expectedPatterns);
        
        // Verify attention pattern completeness
        for (AttentionPattern pattern : dashboard.getAttentionPatterns()) {
            assertThat(pattern.getAverageFocusDurationMinutes())
                .describedAs("Average focus duration should be present in attention patterns")
                .isNotNull()
                .isGreaterThanOrEqualTo(0);
            
            if (pattern.getFocusScore() != null) {
                assertThat(pattern.getFocusScore())
                    .describedAs("Focus score should be within valid range")
                    .isBetween(0.0, 100.0);
            }
        }
    }

    private void verifySubjectProgressCompleteness(ProgressDashboard dashboard, List<LearningSession> sessions) {
        // Verify subject progress is complete
        assertThat(dashboard.getSubjectProgress())
            .describedAs("Subject progress should be displayed")
            .isNotNull();
        
        Map<Subject, SubjectProgress> subjectProgress = dashboard.getSubjectProgress();
        
        // Get unique subjects from sessions
        Set<Subject> sessionsSubjects = sessions.stream()
            .map(LearningSession::getSubject)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        // Verify all subjects from sessions are represented in progress
        for (Subject subject : sessionsSubjects) {
            assertThat(subjectProgress)
                .describedAs("Subject progress should include all subjects from sessions")
                .containsKey(subject);
            
            SubjectProgress progress = subjectProgress.get(subject);
            assertThat(progress.getSubject()).isEqualTo(subject);
            assertThat(progress.getSessionsCompleted())
                .describedAs("Sessions completed should be present for subject %s", subject)
                .isNotNull()
                .isGreaterThan(0);
            
            assertThat(progress.getTimeSpentMinutes())
                .describedAs("Time spent should be present for subject %s", subject)
                .isNotNull()
                .isGreaterThanOrEqualTo(0);
        }
    }

    private void verifyMilestoneCompleteness(ProgressDashboard dashboard) {
        // Verify milestones are present
        assertThat(dashboard.getRecentMilestones())
            .describedAs("Recent milestones should be displayed")
            .isNotNull();
        
        // Verify milestone data completeness
        for (LearningMilestone milestone : dashboard.getRecentMilestones()) {
            assertThat(milestone.getTitle())
                .describedAs("Milestone title should be present")
                .isNotNull()
                .isNotEmpty();
            
            assertThat(milestone.getDescription())
                .describedAs("Milestone description should be present")
                .isNotNull()
                .isNotEmpty();
            
            assertThat(milestone.getAchievedDate())
                .describedAs("Milestone achieved date should be present")
                .isNotNull();
        }
    }

    private void verifyMetricValidRanges(ProgressDashboard dashboard) {
        // Verify all percentage metrics are within valid ranges
        if (dashboard.getOverallAccuracyPercentage() != null) {
            assertThat(dashboard.getOverallAccuracyPercentage())
                .describedAs("Overall accuracy percentage should be between 0 and 100")
                .isBetween(0.0, 100.0);
        }
        
        if (dashboard.getAverageFocusScore() != null) {
            assertThat(dashboard.getAverageFocusScore())
                .describedAs("Average focus score should be between 0 and 100")
                .isBetween(0.0, 100.0);
        }
        
        if (dashboard.getAverageEngagementScore() != null) {
            assertThat(dashboard.getAverageEngagementScore())
                .describedAs("Average engagement score should be between 0 and 100")
                .isBetween(0.0, 100.0);
        }
        
        // Verify time metrics are non-negative
        assertThat(dashboard.getTotalTimeSpentMinutes())
            .describedAs("Total time spent should be non-negative")
            .isGreaterThanOrEqualTo(0);
        
        assertThat(dashboard.getStreakDays())
            .describedAs("Streak days should be non-negative")
            .isGreaterThanOrEqualTo(0);
        
        // Verify session count is non-negative
        assertThat(dashboard.getTotalSessionsCompleted())
            .describedAs("Total sessions completed should be non-negative")
            .isGreaterThanOrEqualTo(0);
    }

    // Generators for property-based testing

    @Provide
    Arbitrary<ChildProfile> validChildProfiles() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50).optional(),
            Arbitraries.integers().between(5, 14),
            validNeurodivergenceSet(),
            validSensoryProfiles()
        ).as((firstName, lastName, age, neurodivergences, sensoryProfile) -> {
            ChildProfile child = new ChildProfile();
            child.setId((long) Math.abs(firstName.hashCode() % 1000) + 1);
            child.setFirstName(firstName);
            child.setLastName(lastName.orElse(null));
            child.setAge(age);
            child.setNeurodivergences(neurodivergences);
            child.setSensoryProfile(sensoryProfile);
            child.setActive(true);
            child.setCreatedAt(LocalDateTime.now().minusDays(30));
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
            Arbitraries.integers().between(0, 100)
        ).as((soundSens, visualSens, motionSens, animSpeed, contrast, volume, brightness) -> {
            SensoryProfile profile = new SensoryProfile();
            profile.setId(1L);
            profile.setSoundSensitivity(soundSens);
            profile.setVisualSensitivity(visualSens);
            profile.setMotionSensitivity(motionSens);
            profile.setAnimationSpeed(animSpeed);
            profile.setContrastLevel(contrast);
            profile.setVolumeLevel(volume);
            profile.setBrightnessLevel(brightness);
            profile.setCreatedAt(LocalDateTime.now().minusDays(1));
            profile.setUpdatedAt(LocalDateTime.now().minusHours(1));
            return profile;
        });
    }

    @Provide
    Arbitrary<List<LearningSession>> completedLearningSessions() {
        return completedLearningSession().list().ofMinSize(0).ofMaxSize(20);
    }

    @Provide
    Arbitrary<LearningSession> completedLearningSession() {
        return Combinators.combine(
            Arbitraries.of(Subject.class),
            Arbitraries.integers().between(1, 60), // duration in minutes
            Arbitraries.doubles().between(0.0, 100.0).optional(), // accuracy percentage
            Arbitraries.doubles().between(0.0, 100.0).optional(), // focus score
            Arbitraries.doubles().between(0.0, 100.0).optional(), // engagement score
            Arbitraries.integers().between(1, 50).optional(), // tasks attempted
            Arbitraries.doubles().between(0.0, 1.0).optional(), // completion rate
            Arbitraries.integers().between(1, 30) // days ago
        ).as((subject, duration, accuracy, focus, engagement, tasksAttempted, completionRate, daysAgo) -> {
            LearningSession session = new LearningSession();
            session.setId((long) Math.abs(subject.hashCode() + duration + daysAgo));
            session.setSubject(subject);
            session.setDurationMinutes(duration);
            
            // Ensure accuracy is within valid range
            Double accuracyValue = accuracy.orElse(null);
            if (accuracyValue != null) {
                accuracyValue = Math.max(0.0, Math.min(100.0, accuracyValue));
            }
            session.setAccuracyPercentage(accuracyValue);
            
            // Ensure focus score is within valid range
            Double focusValue = focus.orElse(null);
            if (focusValue != null) {
                focusValue = Math.max(0.0, Math.min(100.0, focusValue));
            }
            session.setFocusScore(focusValue);
            
            // Ensure engagement score is within valid range
            Double engagementValue = engagement.orElse(null);
            if (engagementValue != null) {
                engagementValue = Math.max(0.0, Math.min(100.0, engagementValue));
            }
            session.setEngagementScore(engagementValue);
            
            // Ensure tasks completed <= tasks attempted
            Integer attemptedValue = tasksAttempted.orElse(null);
            Integer completedValue = null;
            if (attemptedValue != null && completionRate.isPresent()) {
                completedValue = (int) Math.floor(attemptedValue * completionRate.get());
            }
            session.setTasksCompleted(completedValue);
            session.setTasksAttempted(attemptedValue);
            session.setCompleted(true);
            session.setStartTime(LocalDateTime.now().minusDays(daysAgo));
            session.setEndTime(session.getStartTime().plusMinutes(duration));
            return session;
        });
    }

    @Provide
    Arbitrary<List<AttentionPattern>> attentionPatterns() {
        return attentionPattern().list().ofMinSize(0).ofMaxSize(5);
    }

    @Provide
    Arbitrary<AttentionPattern> attentionPattern() {
        return Combinators.combine(
            Arbitraries.integers().between(8, 11), // optimal start hour
            Arbitraries.integers().between(14, 17), // optimal end hour
            Arbitraries.integers().between(5, 30), // average focus duration
            Arbitraries.doubles().between(0.0, 100.0), // focus score
            Arbitraries.of("MORNING", "AFTERNOON", "EVENING"),
            Arbitraries.integers().between(1, 20) // session count
        ).as((startHour, endHour, focusDuration, focusScore, timeOfDay, sessionCount) -> {
            AttentionPattern pattern = new AttentionPattern();
            pattern.setOptimalStartTime(LocalTime.of(startHour, 0));
            pattern.setOptimalEndTime(LocalTime.of(endHour, 0));
            pattern.setAverageFocusDurationMinutes(focusDuration);
            pattern.setFocusScore(focusScore);
            pattern.setTimeOfDay(timeOfDay);
            pattern.setSessionCount(sessionCount);
            pattern.setDistractionTriggers(Arrays.asList("noise", "visual_clutter"));
            pattern.setEngagementFactors(Arrays.asList("rewards", "interactive_content"));
            return pattern;
        });
    }
}