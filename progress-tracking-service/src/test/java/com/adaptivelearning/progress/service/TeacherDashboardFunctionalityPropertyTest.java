package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.enums.*;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.lifecycle.BeforeTry;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for teacher dashboard functionality
 * Feature: adaptive-learning-platform, Property 9: Teacher Dashboard Functionality
 * 
 * Tests that for any teacher dashboard access, the system displays aggregated student progress 
 * while maintaining privacy and providing curriculum-aligned suggestions.
 * 
 * Validates: Requirements 4.1, 4.2, 4.4
 */
class TeacherDashboardFunctionalityPropertyTest {

    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private LearningSessionRepository learningSessionRepository;
    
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
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject dependencies", e);
        }
    }

    /**
     * Property 9: Teacher Dashboard Functionality
     * 
     * For any teacher dashboard access, the system should display aggregated student progress 
     * while maintaining privacy and providing curriculum-aligned suggestions.
     * 
     * This property tests that:
     * 1. Aggregated progress data is displayed for assigned students (Requirements 4.1)
     * 2. Privacy is maintained - no sensitive personal information is exposed (Requirements 4.1)
     * 3. Curriculum-aligned assessments and recommendations are generated (Requirements 4.4)
     * 4. Lesson planning suggestions are based on individual student profiles (Requirements 4.2)
     * 5. Class-wide metrics are properly calculated and displayed
     * 6. All displayed data is within valid ranges and properly formatted
     */
    @Property(tries = 100)
    void teacherDashboardFunctionalityProperty(
            @ForAll("validTeacherEmail") String teacherEmail,
            @ForAll("assignedStudents") List<ChildProfile> students,
            @ForAll("studentSessionsMap") Map<Long, List<LearningSession>> studentSessions) {
        
        // Setup mocks for this test iteration
        when(childProfileRepository.findByTeacherEmail(teacherEmail))
            .thenReturn(students);
        
        // Setup session data for each student
        for (ChildProfile student : students) {
            List<LearningSession> sessions = studentSessions.getOrDefault(student.getId(), new ArrayList<>());
            when(learningSessionRepository.findByChildIdAndCompletedTrueOrderByStartTimeDesc(student.getId()))
                .thenReturn(sessions);
        }
        
        // Generate teacher dashboard
        Map<String, Object> dashboard = progressService.generateTeacherDashboard(teacherEmail);
        
        // Verify aggregated progress data is displayed (Requirements 4.1)
        verifyAggregatedProgressData(dashboard, students);
        
        // Verify privacy is maintained (Requirements 4.1)
        verifyPrivacyMaintenance(dashboard, students);
        
        // Verify curriculum-aligned data is available (Requirements 4.4)
        verifyCurriculumAlignedData(dashboard, students, studentSessions);
        
        // Verify lesson planning data is based on student profiles (Requirements 4.2)
        verifyLessonPlanningData(dashboard, students);
        
        // Verify class-wide metrics are properly calculated
        verifyClassWideMetrics(dashboard, students, studentSessions);
        
        // Verify all metrics are within valid ranges
        verifyMetricValidRanges(dashboard);
    }

    private void verifyAggregatedProgressData(Map<String, Object> dashboard, List<ChildProfile> students) {
        // Requirements 4.1: Display aggregated progress data for assigned students
        assertThat(dashboard)
            .describedAs("Teacher dashboard should not be null")
            .isNotNull();
        
        assertThat(dashboard.get("totalStudents"))
            .describedAs("Total students count should be displayed")
            .isNotNull()
            .isEqualTo(students.size());
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentSummaries = (List<Map<String, Object>>) dashboard.get("students");
        assertThat(studentSummaries)
            .describedAs("Student summaries should be displayed")
            .isNotNull()
            .hasSize(students.size());
        
        // Verify each student summary contains required aggregated data
        for (int i = 0; i < students.size(); i++) {
            ChildProfile expectedStudent = students.get(i);
            Map<String, Object> studentSummary = studentSummaries.get(i);
            
            assertThat(studentSummary.get("childId"))
                .describedAs("Student summary should include child ID")
                .isNotNull()
                .isEqualTo(expectedStudent.getId());
            
            assertThat(studentSummary.get("childName"))
                .describedAs("Student summary should include child name")
                .isNotNull();
            
            assertThat(studentSummary.get("age"))
                .describedAs("Student summary should include age")
                .isNotNull()
                .isEqualTo(expectedStudent.getAge());
            
            assertThat(studentSummary.get("neurodivergences"))
                .describedAs("Student summary should include neurodivergences for educational planning")
                .isNotNull()
                .isEqualTo(expectedStudent.getNeurodivergences());
        }
    }

    private void verifyPrivacyMaintenance(Map<String, Object> dashboard, List<ChildProfile> students) {
        // Requirements 4.1: Maintain privacy while displaying progress data
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentSummaries = (List<Map<String, Object>>) dashboard.get("students");
        
        for (Map<String, Object> studentSummary : studentSummaries) {
            // Verify sensitive information is not exposed
            assertThat(studentSummary)
                .describedAs("Student summary should not contain sensitive personal information")
                .doesNotContainKeys(
                    "parentEmail", "parentPhone", "address", "medicalInfo", 
                    "therapistNotes", "iepDetails", "socialSecurityNumber"
                );
            
            // Verify only educational-relevant information is included
            // Note: Performance fields are only included when recent sessions exist
            Set<String> allowedKeys = Set.of(
                "childId", "childName", "age", "neurodivergences", 
                "recentAccuracy", "recentSessions", "lastSessionDate", "engagementScore"
            );
            
            for (String key : studentSummary.keySet()) {
                assertThat(allowedKeys)
                    .describedAs("Student summary should only contain educational-relevant data, found unexpected key: %s", key)
                    .contains(key);
            }
            
            // Verify name is appropriately formatted (first name + last initial or first name only)
            String childName = (String) studentSummary.get("childName");
            assertThat(childName)
                .describedAs("Child name should be privacy-appropriate")
                .isNotNull()
                .doesNotContain("@") // No email addresses
                .doesNotContain("SSN") // No social security numbers
                .doesNotContain("DOB"); // No full date of birth
        }
    }

    private void verifyCurriculumAlignedData(Map<String, Object> dashboard, List<ChildProfile> students, 
                                           Map<Long, List<LearningSession>> studentSessions) {
        // Requirements 4.4: Generate curriculum-aligned assessments and recommendations
        @SuppressWarnings("unchecked")
        Map<String, Object> classMetrics = (Map<String, Object>) dashboard.get("classMetrics");
        
        assertThat(classMetrics)
            .describedAs("Class metrics should be available for curriculum alignment")
            .isNotNull();
        
        // Verify curriculum-relevant metrics are present
        assertThat(classMetrics.get("classAverageAccuracy"))
            .describedAs("Class average accuracy should be available for curriculum assessment")
            .isNotNull();
        
        assertThat(classMetrics.get("classAverageEngagement"))
            .describedAs("Class average engagement should be available for curriculum planning")
            .isNotNull();
        
        // Verify neurodivergence distribution for curriculum adaptation
        @SuppressWarnings("unchecked")
        Map<String, Long> neurodivergenceDistribution = (Map<String, Long>) classMetrics.get("neurodivergenceDistribution");
        assertThat(neurodivergenceDistribution)
            .describedAs("Neurodivergence distribution should be available for curriculum alignment")
            .isNotNull();
        
        // Verify distribution matches actual student profiles
        Map<String, Long> expectedDistribution = students.stream()
            .flatMap(s -> s.getNeurodivergences().stream())
            .collect(Collectors.groupingBy(Enum::name, Collectors.counting()));
        
        assertThat(neurodivergenceDistribution)
            .describedAs("Neurodivergence distribution should match student profiles")
            .isEqualTo(expectedDistribution);
    }

    private void verifyLessonPlanningData(Map<String, Object> dashboard, List<ChildProfile> students) {
        // Requirements 4.2: Suggest activities based on individual student profiles and learning objectives
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentSummaries = (List<Map<String, Object>>) dashboard.get("students");
        
        for (Map<String, Object> studentSummary : studentSummaries) {
            // Verify data needed for lesson planning is present
            assertThat(studentSummary.get("neurodivergences"))
                .describedAs("Neurodivergences should be available for activity suggestions")
                .isNotNull();
            
            assertThat(studentSummary.get("age"))
                .describedAs("Age should be available for age-appropriate activity suggestions")
                .isNotNull();
            
            // Verify performance metrics for adaptive lesson planning
            if (studentSummary.containsKey("recentAccuracy")) {
                Double recentAccuracy = (Double) studentSummary.get("recentAccuracy");
                if (recentAccuracy != null) {
                    assertThat(recentAccuracy)
                        .describedAs("Recent accuracy should be within valid range for lesson planning")
                        .isBetween(0.0, 100.0);
                }
            }
            
            if (studentSummary.containsKey("engagementScore")) {
                Double engagementScore = (Double) studentSummary.get("engagementScore");
                if (engagementScore != null) {
                    assertThat(engagementScore)
                        .describedAs("Engagement score should be within valid range for lesson planning")
                        .isBetween(0.0, 100.0);
                }
            }
        }
    }

    private void verifyClassWideMetrics(Map<String, Object> dashboard, List<ChildProfile> students, 
                                      Map<Long, List<LearningSession>> studentSessions) {
        @SuppressWarnings("unchecked")
        Map<String, Object> classMetrics = (Map<String, Object>) dashboard.get("classMetrics");
        
        // Calculate expected class metrics based on what the repository would return
        // The implementation limits to 10 sessions per student
        List<LearningSession> allSessions = new ArrayList<>();
        for (ChildProfile student : students) {
            List<LearningSession> sessions = studentSessions.getOrDefault(student.getId(), new ArrayList<>());
            allSessions.addAll(sessions.stream().limit(10).collect(Collectors.toList()));
        }
        
        assertThat(classMetrics.get("totalSessions"))
            .describedAs("Total sessions should match aggregated student sessions")
            .isNotNull()
            .isEqualTo(allSessions.size());
        
        // Verify class average accuracy calculation
        OptionalDouble expectedClassAvgAccuracy = allSessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        Double actualClassAvgAccuracy = (Double) classMetrics.get("classAverageAccuracy");
        if (expectedClassAvgAccuracy.isPresent()) {
            assertThat(actualClassAvgAccuracy)
                .describedAs("Class average accuracy should match calculated value")
                .isCloseTo(expectedClassAvgAccuracy.getAsDouble(), within(0.01));
        } else {
            assertThat(actualClassAvgAccuracy)
                .describedAs("Class average accuracy should be 0.0 when no accuracy data exists")
                .isEqualTo(0.0);
        }
        
        // Verify class average engagement calculation
        OptionalDouble expectedClassAvgEngagement = allSessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .mapToDouble(LearningSession::getEngagementScore)
            .average();
        
        Double actualClassAvgEngagement = (Double) classMetrics.get("classAverageEngagement");
        if (expectedClassAvgEngagement.isPresent()) {
            assertThat(actualClassAvgEngagement)
                .describedAs("Class average engagement should match calculated value")
                .isCloseTo(expectedClassAvgEngagement.getAsDouble(), within(0.01));
        } else {
            assertThat(actualClassAvgEngagement)
                .describedAs("Class average engagement should be 0.0 when no engagement data exists")
                .isEqualTo(0.0);
        }
    }

    private void verifyMetricValidRanges(Map<String, Object> dashboard) {
        // Verify all metrics are within valid ranges
        assertThat((Integer) dashboard.get("totalStudents"))
            .describedAs("Total students should be non-negative")
            .isGreaterThanOrEqualTo(0);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> classMetrics = (Map<String, Object>) dashboard.get("classMetrics");
        
        Double classAvgAccuracy = (Double) classMetrics.get("classAverageAccuracy");
        assertThat(classAvgAccuracy)
            .describedAs("Class average accuracy should be between 0 and 100")
            .isBetween(0.0, 100.0);
        
        Double classAvgEngagement = (Double) classMetrics.get("classAverageEngagement");
        assertThat(classAvgEngagement)
            .describedAs("Class average engagement should be between 0 and 100")
            .isBetween(0.0, 100.0);
        
        Integer totalSessions = (Integer) classMetrics.get("totalSessions");
        assertThat(totalSessions)
            .describedAs("Total sessions should be non-negative")
            .isGreaterThanOrEqualTo(0);
        
        // Verify student-level metrics
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> studentSummaries = (List<Map<String, Object>>) dashboard.get("students");
        
        for (Map<String, Object> studentSummary : studentSummaries) {
            if (studentSummary.containsKey("recentAccuracy")) {
                Double recentAccuracy = (Double) studentSummary.get("recentAccuracy");
                if (recentAccuracy != null) {
                    assertThat(recentAccuracy)
                        .describedAs("Student recent accuracy should be between 0 and 100")
                        .isBetween(0.0, 100.0);
                }
            }
            
            if (studentSummary.containsKey("engagementScore")) {
                Double engagementScore = (Double) studentSummary.get("engagementScore");
                if (engagementScore != null) {
                    assertThat(engagementScore)
                        .describedAs("Student engagement score should be between 0 and 100")
                        .isBetween(0.0, 100.0);
                }
            }
            
            if (studentSummary.containsKey("recentSessions")) {
                Integer recentSessions = (Integer) studentSummary.get("recentSessions");
                if (recentSessions != null) {
                    assertThat(recentSessions)
                        .describedAs("Student recent sessions should be non-negative")
                        .isGreaterThanOrEqualTo(0);
                }
            }
        }
    }

    // Generators for property-based testing

    @Provide
    Arbitrary<String> validTeacherEmail() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
            Arbitraries.of("gmail.com", "school.edu", "district.org", "teacher.net")
        ).as((username, domain) -> username.toLowerCase() + "@" + domain);
    }

    @Provide
    Arbitrary<List<ChildProfile>> assignedStudents() {
        return validChildProfile().list().ofMinSize(0).ofMaxSize(15);
    }

    @Provide
    Arbitrary<ChildProfile> validChildProfile() {
        return Combinators.combine(
            privacyCompliantName(),
            privacyCompliantName().optional(),
            Arbitraries.integers().between(5, 14),
            validNeurodivergenceSet(),
            validSensoryProfile()
        ).as((firstName, lastName, age, neurodivergences, sensoryProfile) -> {
            ChildProfile child = new ChildProfile();
            child.setId((long) Math.abs(firstName.hashCode() % 10000) + 1);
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
    Arbitrary<String> privacyCompliantName() {
        return Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50)
            .filter(name -> !name.toUpperCase().contains("DOB") && 
                           !name.contains("@") && 
                           !name.toUpperCase().contains("SSN"));
    }

    @Provide
    Arbitrary<Set<Neurodivergence>> validNeurodivergenceSet() {
        return Arbitraries.of(Neurodivergence.class)
            .set()
            .ofMinSize(1)
            .ofMaxSize(3);
    }

    @Provide
    Arbitrary<SensoryProfile> validSensoryProfile() {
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
    Arbitrary<Map<Long, List<LearningSession>>> studentSessionsMap() {
        return assignedStudents().flatMap(students -> {
            Map<Long, List<LearningSession>> sessionsMap = new HashMap<>();
            for (ChildProfile student : students) {
                // Generate sessions for each student
                List<LearningSession> sessions = completedLearningSessions().sample();
                sessionsMap.put(student.getId(), sessions);
            }
            return Arbitraries.just(sessionsMap);
        });
    }

    @Provide
    Arbitrary<List<LearningSession>> completedLearningSessions() {
        return completedLearningSession().list().ofMinSize(0).ofMaxSize(10);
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
}