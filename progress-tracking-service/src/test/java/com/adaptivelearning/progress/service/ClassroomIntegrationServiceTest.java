package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.models.enums.DifficultyLevel;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.progress.dto.*;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ClassroomIntegrationService
 */
@ExtendWith(MockitoExtension.class)
class ClassroomIntegrationServiceTest {
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private LearningSessionRepository learningSessionRepository;
    
    @Mock
    private BehavioralAnalysisService behavioralAnalysisService;
    
    @InjectMocks
    private ClassroomIntegrationService classroomIntegrationService;
    
    private ChildProfile testChild1;
    private ChildProfile testChild2;
    private List<LearningSession> testSessions;
    
    @BeforeEach
    void setUp() {
        // Create test child profiles
        testChild1 = new ChildProfile();
        testChild1.setId(1L);
        testChild1.setFirstName("Alice");
        testChild1.setAge(8);
        testChild1.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        testChild1.setActive(true);
        
        testChild2 = new ChildProfile();
        testChild2.setId(2L);
        testChild2.setFirstName("Bob");
        testChild2.setAge(9);
        testChild2.setNeurodivergences(Set.of(Neurodivergence.AUTISM));
        testChild2.setActive(true);
        
        // Create test learning sessions
        testSessions = new ArrayList<>();
        LearningSession session1 = new LearningSession();
        session1.setId(1L);
        session1.setChild(testChild1);
        session1.setSubject(Subject.MATH);
        session1.setAccuracyPercentage(85.0);
        session1.setCompleted(true);
        session1.setStartTime(LocalDateTime.now().minusDays(1));
        testSessions.add(session1);
        
        LearningSession session2 = new LearningSession();
        session2.setId(2L);
        session2.setChild(testChild2);
        session2.setSubject(Subject.MATH);
        session2.setAccuracyPercentage(78.0);
        session2.setCompleted(true);
        session2.setStartTime(LocalDateTime.now().minusDays(2));
        testSessions.add(session2);
    }
    
    @Test
    void testCreateClassroomGroup() {
        // Test creating a classroom group
        String groupName = "Grade 3 Math";
        String teacherEmail = "teacher@school.edu";
        String teacherName = "Ms. Johnson";
        String gradeLevel = "3";
        
        ClassroomGroup result = classroomIntegrationService.createClassroomGroup(
            groupName, teacherEmail, teacherName, gradeLevel);
        
        assertNotNull(result);
        assertEquals(groupName, result.getGroupName());
        assertEquals(teacherEmail, result.getTeacherEmail());
        assertEquals(teacherName, result.getTeacherName());
        assertEquals(gradeLevel, result.getGradeLevel());
        assertTrue(result.isActive());
        assertNotNull(result.getId());
        assertNotNull(result.getCreatedAt());
    }
    
    @Test
    void testAddStudentsToGroup() {
        // Mock repository calls
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1, testChild2));
        
        List<Long> studentIds = Arrays.asList(1L, 2L);
        Long groupId = 123L;
        
        ClassroomGroup result = classroomIntegrationService.addStudentsToGroup(groupId, studentIds);
        
        assertNotNull(result);
        assertEquals(groupId, result.getId());
        assertEquals(studentIds, result.getStudentIds());
        
        verify(childProfileRepository).findAllById(studentIds);
    }
    
    @Test
    void testAddStudentsToGroup_InvalidStudentIds() {
        // Mock repository to return fewer students than requested
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1)); // Only return one student
        
        List<Long> studentIds = Arrays.asList(1L, 2L, 999L); // Request three students
        Long groupId = 123L;
        
        assertThrows(IllegalArgumentException.class, () -> {
            classroomIntegrationService.addStudentsToGroup(groupId, studentIds);
        });
    }
    
    @Test
    void testGenerateLessonPlan() {
        // Mock repository calls
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1, testChild2));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(1L, Subject.MATH))
            .thenReturn(testSessions.subList(0, 1));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(2L, Subject.MATH))
            .thenReturn(testSessions.subList(1, 2));
        
        List<Long> studentIds = Arrays.asList(1L, 2L);
        Subject subject = Subject.MATH;
        String gradeLevel = "3";
        List<String> objectives = Arrays.asList("Add two-digit numbers", "Solve word problems");
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            studentIds, subject, gradeLevel, objectives);
        
        assertNotNull(result);
        assertEquals("Adaptive MATH Lesson", result.getTitle());
        assertEquals(subject, result.getSubject());
        assertEquals(gradeLevel, result.getGradeLevel());
        assertEquals(objectives, result.getLearningObjectives());
        assertNotNull(result.getBaseDifficulty());
        assertNotNull(result.getRecommendedActivities());
        assertNotNull(result.getAdaptationStrategies());
        assertNotNull(result.getRequiredMaterials());
        assertNotNull(result.getAssessmentCriteria());
        assertTrue(result.getEstimatedDurationMinutes() > 0);
        
        // Verify adaptation strategies include ADHD and Autism adaptations
        Map<String, Object> adaptations = result.getAdaptationStrategies();
        assertTrue(adaptations.containsKey("adhd_adaptations"));
        assertTrue(adaptations.containsKey("autism_adaptations"));
        assertTrue(adaptations.containsKey("universal_design"));
        
        verify(childProfileRepository).findAllById(studentIds);
    }
    
    @Test
    void testGetCurriculumAlignment() {
        Subject subject = Subject.MATH;
        String gradeLevel = "3";
        String standard = "Common Core";
        
        List<CurriculumAlignment> result = classroomIntegrationService.getCurriculumAlignment(
            subject, gradeLevel, standard);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        CurriculumAlignment alignment = result.get(0);
        assertEquals(standard, alignment.getCurriculumStandard());
        assertEquals(gradeLevel, alignment.getGradeLevel());
        assertNotNull(alignment.getStandardCode());
        assertNotNull(alignment.getStandardDescription());
        assertNotNull(alignment.getAlignedObjectives());
        assertTrue(alignment.getAlignmentScore() > 0.0);
    }
    
    @Test
    void testGetAvailableIntegrations() {
        List<EducationalSystemIntegration> result = classroomIntegrationService.getAvailableIntegrations();
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Verify expected integrations are present
        List<String> systemNames = result.stream()
            .map(EducationalSystemIntegration::getSystemName)
            .toList();
        
        assertTrue(systemNames.contains("Google Classroom"));
        assertTrue(systemNames.contains("Canvas"));
        assertTrue(systemNames.contains("PowerSchool"));
        assertTrue(systemNames.contains("Schoology"));
        
        // Verify each integration has supported features
        for (EducationalSystemIntegration integration : result) {
            assertNotNull(integration.getSupportedFeatures());
            assertFalse(integration.getSupportedFeatures().isEmpty());
        }
    }
    
    @Test
    void testConfigureIntegration() {
        String systemName = "Google Classroom";
        Map<String, String> config = new HashMap<>();
        config.put("apiEndpoint", "https://classroom.googleapis.com/v1");
        config.put("clientId", "test-client-id");
        config.put("clientSecret", "test-client-secret");
        
        EducationalSystemIntegration result = classroomIntegrationService.configureIntegration(
            systemName, config);
        
        assertNotNull(result);
        assertEquals(systemName, result.getSystemName());
        assertEquals(config.get("apiEndpoint"), result.getApiEndpoint());
        assertEquals(config, result.getAuthenticationConfig());
        assertTrue(result.isActive());
        assertEquals("CONFIGURED", result.getSyncStatus());
        assertNotNull(result.getLastSync());
    }
    
    @Test
    void testConfigureIntegration_InvalidSystem() {
        String invalidSystemName = "NonExistentSystem";
        Map<String, String> config = new HashMap<>();
        
        assertThrows(IllegalArgumentException.class, () -> {
            classroomIntegrationService.configureIntegration(invalidSystemName, config);
        });
    }
    
    @Test
    void testGetGroupActivityRecommendations() {
        // Mock repository calls
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1, testChild2));
        
        List<Long> studentIds = Arrays.asList(1L, 2L);
        Subject subject = Subject.MATH;
        
        List<ActivityRecommendation> result = classroomIntegrationService.getGroupActivityRecommendations(
            studentIds, subject);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Verify recommendations include collaborative activities
        List<String> activityTypes = result.stream()
            .map(ActivityRecommendation::getActivityType)
            .toList();
        
        assertTrue(activityTypes.contains("collaborative"));
        assertTrue(activityTypes.contains("investigation"));
        assertTrue(activityTypes.contains("stations"));
        
        // Verify each recommendation has required fields
        for (ActivityRecommendation activity : result) {
            assertNotNull(activity.getActivityId());
            assertNotNull(activity.getTitle());
            assertNotNull(activity.getDescription());
            assertNotNull(activity.getActivityType());
            assertNotNull(activity.getEstimatedDurationMinutes());
            assertNotNull(activity.getOptimizedFor());
            assertNotNull(activity.getConfidenceScore());
            assertNotNull(activity.getRationale());
            assertTrue(activity.getEstimatedDurationMinutes() > 0);
            assertTrue(activity.getConfidenceScore() > 0.0);
        }
        
        verify(childProfileRepository).findAllById(studentIds);
    }
    
    @Test
    void testCurriculumAlignmentForDifferentSubjects() {
        String gradeLevel = "4";
        String standard = "Common Core";
        
        // Test different subjects
        Subject[] subjects = {Subject.MATH, Subject.READING, Subject.SCIENCE, Subject.SOCIAL_SKILLS};
        
        for (Subject subject : subjects) {
            List<CurriculumAlignment> result = classroomIntegrationService.getCurriculumAlignment(
                subject, gradeLevel, standard);
            
            assertNotNull(result, "Result should not be null for subject: " + subject);
            assertFalse(result.isEmpty(), "Result should not be empty for subject: " + subject);
            
            CurriculumAlignment alignment = result.get(0);
            assertEquals(standard, alignment.getCurriculumStandard());
            assertEquals(gradeLevel, alignment.getGradeLevel());
            assertTrue(alignment.getStandardCode().contains(gradeLevel));
        }
    }
    
    @Test
    void testLessonPlanAdaptationStrategies() {
        // Create child with multiple neurodivergences
        ChildProfile complexChild = new ChildProfile();
        complexChild.setId(3L);
        complexChild.setFirstName("Charlie");
        complexChild.setAge(8);
        complexChild.setNeurodivergences(Set.of(Neurodivergence.ADHD, Neurodivergence.DYSLEXIA));
        complexChild.setActive(true);
        
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1, testChild2, complexChild));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(anyLong(), any(Subject.class)))
            .thenReturn(testSessions);
        
        List<Long> studentIds = Arrays.asList(1L, 2L, 3L);
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            studentIds, Subject.READING, "3", Arrays.asList("Reading comprehension"));
        
        Map<String, Object> adaptations = result.getAdaptationStrategies();
        
        // Should include adaptations for all represented neurodivergences
        assertTrue(adaptations.containsKey("adhd_adaptations"));
        assertTrue(adaptations.containsKey("autism_adaptations"));
        assertTrue(adaptations.containsKey("dyslexia_adaptations"));
        assertTrue(adaptations.containsKey("universal_design"));
        
        // Verify adaptation content
        @SuppressWarnings("unchecked")
        List<String> adhdAdaptations = (List<String>) adaptations.get("adhd_adaptations");
        assertFalse(adhdAdaptations.isEmpty());
        assertTrue(adhdAdaptations.stream().anyMatch(s -> s.contains("movement")));
        
        @SuppressWarnings("unchecked")
        List<String> dyslexiaAdaptations = (List<String>) adaptations.get("dyslexia_adaptations");
        assertFalse(dyslexiaAdaptations.isEmpty());
        assertTrue(dyslexiaAdaptations.stream().anyMatch(s -> s.contains("multi-sensory")));
    }
    
    @Test
    void testCreateClassroomGroup_WithNullValues() {
        // Test creating group with null teacher name and grade level
        String groupName = "Test Group";
        String teacherEmail = "teacher@school.edu";
        
        ClassroomGroup result = classroomIntegrationService.createClassroomGroup(
            groupName, teacherEmail, null, null);
        
        assertNotNull(result);
        assertEquals(groupName, result.getGroupName());
        assertEquals(teacherEmail, result.getTeacherEmail());
        assertNull(result.getTeacherName());
        assertNull(result.getGradeLevel());
        assertTrue(result.isActive());
    }
    
    @Test
    void testAddStudentsToGroup_EmptyStudentList() {
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Collections.emptyList());
        
        List<Long> emptyStudentIds = Collections.emptyList();
        Long groupId = 123L;
        
        ClassroomGroup result = classroomIntegrationService.addStudentsToGroup(groupId, emptyStudentIds);
        
        assertNotNull(result);
        assertEquals(groupId, result.getId());
        assertTrue(result.getStudentIds().isEmpty());
    }
    
    @Test
    void testGenerateLessonPlan_EmptyStudentList() {
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Collections.emptyList());
        
        List<Long> emptyStudentIds = Collections.emptyList();
        Subject subject = Subject.MATH;
        String gradeLevel = "3";
        List<String> objectives = Arrays.asList("Basic math skills");
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            emptyStudentIds, subject, gradeLevel, objectives);
        
        assertNotNull(result);
        assertEquals("Adaptive MATH Lesson", result.getTitle());
        assertEquals(subject, result.getSubject());
        assertEquals(gradeLevel, result.getGradeLevel());
        assertEquals(objectives, result.getLearningObjectives());
        
        // Should still have basic adaptation strategies
        Map<String, Object> adaptations = result.getAdaptationStrategies();
        assertTrue(adaptations.containsKey("universal_design"));
    }
    
    @Test
    void testGenerateLessonPlan_NoRecentSessions() {
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1, testChild2));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(anyLong(), any(Subject.class)))
            .thenReturn(Collections.emptyList());
        
        List<Long> studentIds = Arrays.asList(1L, 2L);
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            studentIds, Subject.READING, "3", Arrays.asList("Reading comprehension"));
        
        assertNotNull(result);
        assertNotNull(result.getBaseDifficulty());
        // Should default to a reasonable difficulty when no session data available
        assertTrue(result.getEstimatedDurationMinutes() > 0);
    }
    
    @Test
    void testGetCurriculumAlignment_AllSubjects() {
        String gradeLevel = "4";
        String standard = "Common Core";
        
        // Test all supported subjects
        Subject[] allSubjects = Subject.values();
        
        for (Subject subject : allSubjects) {
            List<CurriculumAlignment> result = classroomIntegrationService.getCurriculumAlignment(
                subject, gradeLevel, standard);
            
            assertNotNull(result, "Result should not be null for subject: " + subject);
            assertFalse(result.isEmpty(), "Result should not be empty for subject: " + subject);
            
            CurriculumAlignment alignment = result.get(0);
            assertEquals(standard, alignment.getCurriculumStandard());
            assertEquals(gradeLevel, alignment.getGradeLevel());
            assertNotNull(alignment.getStandardCode());
            assertNotNull(alignment.getStandardDescription());
            assertNotNull(alignment.getAlignedObjectives());
            assertTrue(alignment.getAlignmentScore() > 0.0);
            assertTrue(alignment.getAlignmentScore() <= 1.0);
        }
    }
    
    @Test
    void testGetCurriculumAlignment_DifferentStandards() {
        Subject subject = Subject.MATH;
        String gradeLevel = "3";
        
        // Test different curriculum standards
        String[] standards = {"Common Core", "State Standards", "International Baccalaureate"};
        
        for (String standard : standards) {
            List<CurriculumAlignment> result = classroomIntegrationService.getCurriculumAlignment(
                subject, gradeLevel, standard);
            
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertEquals(standard, result.get(0).getCurriculumStandard());
        }
    }
    
    @Test
    void testConfigureIntegration_EmptyConfig() {
        String systemName = "Google Classroom";
        Map<String, String> emptyConfig = new HashMap<>();
        
        EducationalSystemIntegration result = classroomIntegrationService.configureIntegration(
            systemName, emptyConfig);
        
        assertNotNull(result);
        assertEquals(systemName, result.getSystemName());
        assertEquals(emptyConfig, result.getAuthenticationConfig());
        assertTrue(result.isActive());
        assertEquals("CONFIGURED", result.getSyncStatus());
    }
    
    @Test
    void testGetGroupActivityRecommendations_EmptyStudentList() {
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Collections.emptyList());
        
        List<Long> emptyStudentIds = Collections.emptyList();
        Subject subject = Subject.MATH;
        
        List<ActivityRecommendation> result = classroomIntegrationService.getGroupActivityRecommendations(
            emptyStudentIds, subject);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Should still provide general recommendations
        for (ActivityRecommendation activity : result) {
            assertNotNull(activity.getActivityId());
            assertNotNull(activity.getTitle());
            assertNotNull(activity.getDescription());
            assertTrue(activity.getEstimatedDurationMinutes() > 0);
            assertTrue(activity.getConfidenceScore() > 0.0);
        }
    }
    
    @Test
    void testGetGroupActivityRecommendations_SingleNeurodivergence() {
        // Test with students having only one type of neurodivergence
        ChildProfile adhdChild = new ChildProfile();
        adhdChild.setId(3L);
        adhdChild.setFirstName("Charlie");
        adhdChild.setAge(8);
        adhdChild.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        adhdChild.setActive(true);
        
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(adhdChild));
        
        List<Long> studentIds = Arrays.asList(3L);
        Subject subject = Subject.SCIENCE;
        
        List<ActivityRecommendation> result = classroomIntegrationService.getGroupActivityRecommendations(
            studentIds, subject);
        
        assertNotNull(result);
        assertFalse(result.isEmpty());
        
        // Verify activities are optimized for ADHD
        boolean hasAdhdOptimization = result.stream()
            .anyMatch(activity -> activity.getOptimizedFor().contains(Neurodivergence.ADHD));
        assertTrue(hasAdhdOptimization);
    }
    
    @Test
    void testGetAvailableIntegrations_VerifyAllIntegrations() {
        List<EducationalSystemIntegration> result = classroomIntegrationService.getAvailableIntegrations();
        
        assertNotNull(result);
        assertEquals(4, result.size()); // Should have 4 integrations
        
        // Verify specific integrations and their properties
        Map<String, EducationalSystemIntegration> integrationMap = result.stream()
            .collect(Collectors.toMap(EducationalSystemIntegration::getSystemName, i -> i));
        
        // Google Classroom
        assertTrue(integrationMap.containsKey("Google Classroom"));
        EducationalSystemIntegration googleClassroom = integrationMap.get("Google Classroom");
        assertEquals("LMS", googleClassroom.getSystemType());
        assertTrue(googleClassroom.getSupportedFeatures().containsKey("roster_sync"));
        assertTrue((Boolean) googleClassroom.getSupportedFeatures().get("roster_sync"));
        
        // Canvas
        assertTrue(integrationMap.containsKey("Canvas"));
        EducationalSystemIntegration canvas = integrationMap.get("Canvas");
        assertEquals("LMS", canvas.getSystemType());
        assertTrue(canvas.getSupportedFeatures().containsKey("outcome_alignment"));
        
        // PowerSchool
        assertTrue(integrationMap.containsKey("PowerSchool"));
        EducationalSystemIntegration powerSchool = integrationMap.get("PowerSchool");
        assertEquals("SIS", powerSchool.getSystemType());
        assertTrue(powerSchool.getSupportedFeatures().containsKey("iep_sync"));
        
        // Schoology
        assertTrue(integrationMap.containsKey("Schoology"));
        EducationalSystemIntegration schoology = integrationMap.get("Schoology");
        assertEquals("LMS", schoology.getSystemType());
        assertTrue(schoology.getSupportedFeatures().containsKey("analytics_sync"));
    }
    
    @Test
    void testLessonPlanGeneration_HighPerformanceStudents() {
        // Create high-performing learning sessions
        LearningSession highPerformanceSession = new LearningSession();
        highPerformanceSession.setId(3L);
        highPerformanceSession.setChild(testChild1);
        highPerformanceSession.setSubject(Subject.MATH);
        highPerformanceSession.setAccuracyPercentage(95.0);
        highPerformanceSession.setCompleted(true);
        
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild1));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(1L, Subject.MATH))
            .thenReturn(Arrays.asList(highPerformanceSession));
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            Arrays.asList(1L), Subject.MATH, "3", Arrays.asList("Advanced problem solving"));
        
        assertNotNull(result);
        assertEquals(DifficultyLevel.HARD, result.getBaseDifficulty());
    }
    
    @Test
    void testLessonPlanGeneration_LowPerformanceStudents() {
        // Create low-performing learning sessions
        LearningSession lowPerformanceSession = new LearningSession();
        lowPerformanceSession.setId(4L);
        lowPerformanceSession.setChild(testChild2);
        lowPerformanceSession.setSubject(Subject.READING);
        lowPerformanceSession.setAccuracyPercentage(65.0);
        lowPerformanceSession.setCompleted(true);
        
        when(childProfileRepository.findAllById(anyList()))
            .thenReturn(Arrays.asList(testChild2));
        when(learningSessionRepository.findByChildIdAndSubjectAndCompletedTrue(2L, Subject.READING))
            .thenReturn(Arrays.asList(lowPerformanceSession));
        
        LessonPlan result = classroomIntegrationService.generateLessonPlan(
            Arrays.asList(2L), Subject.READING, "3", Arrays.asList("Basic reading skills"));
        
        assertNotNull(result);
        assertEquals(DifficultyLevel.VERY_EASY, result.getBaseDifficulty());
    }
}