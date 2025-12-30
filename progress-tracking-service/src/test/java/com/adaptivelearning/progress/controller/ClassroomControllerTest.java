package com.adaptivelearning.progress.controller;

import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.progress.dto.*;
import com.adaptivelearning.progress.service.ClassroomIntegrationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for ClassroomController
 */
@WebMvcTest(ClassroomController.class)
class ClassroomControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private ClassroomIntegrationService classroomIntegrationService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private ClassroomGroup testGroup;
    private LessonPlan testLessonPlan;
    private List<CurriculumAlignment> testAlignments;
    private List<EducationalSystemIntegration> testIntegrations;
    private List<ActivityRecommendation> testActivities;
    
    @BeforeEach
    void setUp() {
        // Create test classroom group
        testGroup = new ClassroomGroup(1L, "Grade 3 Math", "teacher@school.edu");
        testGroup.setTeacherName("Ms. Johnson");
        testGroup.setGradeLevel("3");
        testGroup.setStudentIds(Arrays.asList(1L, 2L, 3L));
        
        // Create test lesson plan
        testLessonPlan = new LessonPlan("Test Lesson", Subject.MATH, "3");
        testLessonPlan.setId(1L);
        testLessonPlan.setLearningObjectives(Arrays.asList("Add numbers", "Solve problems"));
        testLessonPlan.setEstimatedDurationMinutes(45);
        
        // Create test curriculum alignments
        CurriculumAlignment alignment = new CurriculumAlignment("Common Core", "MATH.3.NBT", "3");
        alignment.setStandardDescription("Number and Operations in Base Ten");
        alignment.setAlignmentScore(0.92);
        testAlignments = Arrays.asList(alignment);
        
        // Create test integrations
        EducationalSystemIntegration integration = new EducationalSystemIntegration("Google Classroom", "LMS");
        integration.setSupportedFeatures(Map.of("roster_sync", true, "grade_passback", true));
        testIntegrations = Arrays.asList(integration);
        
        // Create test activities
        ActivityRecommendation activity = new ActivityRecommendation("test-activity", "Test Activity", "Test description");
        activity.setActivityType("collaborative");
        activity.setEstimatedDurationMinutes(20);
        activity.setConfidenceScore(0.85);
        testActivities = Arrays.asList(activity);
    }
    
    @Test
    void testCreateClassroomGroup() throws Exception {
        when(classroomIntegrationService.createClassroomGroup(anyString(), anyString(), anyString(), anyString()))
            .thenReturn(testGroup);
        
        Map<String, Object> request = Map.of(
            "groupName", "Grade 3 Math",
            "teacherEmail", "teacher@school.edu",
            "teacherName", "Ms. Johnson",
            "gradeLevel", "3"
        );
        
        mockMvc.perform(post("/api/classroom/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.groupName").value("Grade 3 Math"))
                .andExpect(jsonPath("$.teacherEmail").value("teacher@school.edu"))
                .andExpect(jsonPath("$.teacherName").value("Ms. Johnson"))
                .andExpect(jsonPath("$.gradeLevel").value("3"));
        
        verify(classroomIntegrationService).createClassroomGroup(
            "Grade 3 Math", "teacher@school.edu", "Ms. Johnson", "3");
    }
    
    @Test
    void testCreateClassroomGroup_MissingRequiredFields() throws Exception {
        Map<String, Object> request = Map.of(
            "groupName", "Grade 3 Math"
            // Missing teacherEmail
        );
        
        mockMvc.perform(post("/api/classroom/groups")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        
        verify(classroomIntegrationService, never()).createClassroomGroup(anyString(), anyString(), anyString(), anyString());
    }
    
    @Test
    void testAddStudentsToGroup() throws Exception {
        when(classroomIntegrationService.addStudentsToGroup(anyLong(), anyList()))
            .thenReturn(testGroup);
        
        Map<String, List<Long>> request = Map.of("studentIds", Arrays.asList(1L, 2L, 3L));
        
        mockMvc.perform(post("/api/classroom/groups/1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.studentIds").isArray())
                .andExpect(jsonPath("$.studentIds.length()").value(3));
        
        verify(classroomIntegrationService).addStudentsToGroup(eq(1L), anyList());
    }
    
    @Test
    void testAddStudentsToGroup_EmptyStudentList() throws Exception {
        Map<String, List<Long>> request = Map.of("studentIds", Collections.emptyList());
        
        mockMvc.perform(post("/api/classroom/groups/1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        
        verify(classroomIntegrationService, never()).addStudentsToGroup(anyLong(), anyList());
    }
    
    @Test
    void testAddStudentsToGroup_InvalidStudentIds() throws Exception {
        when(classroomIntegrationService.addStudentsToGroup(anyLong(), anyList()))
            .thenThrow(new IllegalArgumentException("Invalid student IDs"));
        
        Map<String, List<Long>> request = Map.of("studentIds", Arrays.asList(999L));
        
        mockMvc.perform(post("/api/classroom/groups/1/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGenerateLessonPlan() throws Exception {
        when(classroomIntegrationService.generateLessonPlan(anyList(), any(Subject.class), anyString(), anyList()))
            .thenReturn(testLessonPlan);
        
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "MATH",
            "gradeLevel", "3",
            "learningObjectives", Arrays.asList("Add numbers", "Solve problems")
        );
        
        mockMvc.perform(post("/api/classroom/lesson-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.title").value("Test Lesson"))
                .andExpect(jsonPath("$.subject").value("MATH"))
                .andExpect(jsonPath("$.gradeLevel").value("3"))
                .andExpect(jsonPath("$.estimatedDurationMinutes").value(45));
        
        verify(classroomIntegrationService).generateLessonPlan(
            anyList(), eq(Subject.MATH), eq("3"), anyList());
    }
    
    @Test
    void testGenerateLessonPlan_InvalidSubject() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "INVALID_SUBJECT",
            "gradeLevel", "3",
            "learningObjectives", Arrays.asList("Add numbers")
        );
        
        mockMvc.perform(post("/api/classroom/lesson-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        
        verify(classroomIntegrationService, never()).generateLessonPlan(anyList(), any(Subject.class), anyString(), anyList());
    }
    
    @Test
    void testGetCurriculumAlignment() throws Exception {
        when(classroomIntegrationService.getCurriculumAlignment(any(Subject.class), anyString(), anyString()))
            .thenReturn(testAlignments);
        
        mockMvc.perform(get("/api/classroom/curriculum-alignment")
                .param("subject", "MATH")
                .param("gradeLevel", "3")
                .param("curriculumStandard", "Common Core"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].curriculumStandard").value("Common Core"))
                .andExpect(jsonPath("$[0].standardCode").value("MATH.3.NBT"))
                .andExpect(jsonPath("$[0].gradeLevel").value("3"));
        
        verify(classroomIntegrationService).getCurriculumAlignment(Subject.MATH, "3", "Common Core");
    }
    
    @Test
    void testGetCurriculumAlignment_DefaultStandard() throws Exception {
        when(classroomIntegrationService.getCurriculumAlignment(any(Subject.class), anyString(), anyString()))
            .thenReturn(testAlignments);
        
        mockMvc.perform(get("/api/classroom/curriculum-alignment")
                .param("subject", "MATH")
                .param("gradeLevel", "3"))
                .andExpect(status().isOk());
        
        verify(classroomIntegrationService).getCurriculumAlignment(Subject.MATH, "3", "Common Core");
    }
    
    @Test
    void testGetAvailableIntegrations() throws Exception {
        when(classroomIntegrationService.getAvailableIntegrations())
            .thenReturn(testIntegrations);
        
        mockMvc.perform(get("/api/classroom/integrations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].systemName").value("Google Classroom"))
                .andExpect(jsonPath("$[0].systemType").value("LMS"));
        
        verify(classroomIntegrationService).getAvailableIntegrations();
    }
    
    @Test
    void testConfigureIntegration() throws Exception {
        EducationalSystemIntegration configuredIntegration = new EducationalSystemIntegration("Google Classroom", "LMS");
        configuredIntegration.setActive(true);
        configuredIntegration.setSyncStatus("CONFIGURED");
        
        when(classroomIntegrationService.configureIntegration(anyString(), anyMap()))
            .thenReturn(configuredIntegration);
        
        Map<String, String> config = Map.of(
            "apiEndpoint", "https://classroom.googleapis.com/v1",
            "clientId", "test-client-id"
        );
        
        mockMvc.perform(post("/api/classroom/integrations/Google Classroom/configure")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(config)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.systemName").value("Google Classroom"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.syncStatus").value("CONFIGURED"));
        
        verify(classroomIntegrationService).configureIntegration("Google Classroom", config);
    }
    
    @Test
    void testGetGroupActivityRecommendations() throws Exception {
        when(classroomIntegrationService.getGroupActivityRecommendations(anyList(), any(Subject.class)))
            .thenReturn(testActivities);
        
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "MATH"
        );
        
        mockMvc.perform(post("/api/classroom/group-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].activityId").value("test-activity"))
                .andExpect(jsonPath("$[0].title").value("Test Activity"))
                .andExpect(jsonPath("$[0].activityType").value("collaborative"));
        
        verify(classroomIntegrationService).getGroupActivityRecommendations(anyList(), eq(Subject.MATH));
    }
    
    @Test
    void testGetTeacherDashboard() throws Exception {
        mockMvc.perform(get("/api/classroom/teacher-dashboard")
                .param("teacherEmail", "teacher@school.edu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherEmail").value("teacher@school.edu"))
                .andExpect(jsonPath("$.classroomFeatures").exists())
                .andExpect(jsonPath("$.classroomFeatures.groupManagement").value(true))
                .andExpect(jsonPath("$.classroomFeatures.lessonPlanning").value(true))
                .andExpect(jsonPath("$.classroomFeatures.curriculumAlignment").value(true))
                .andExpect(jsonPath("$.classroomFeatures.systemIntegrations").value(true));
    }
    
    @Test
    void testGenerateAssessmentRecommendations() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "MATH",
            "curriculumStandard", "Common Core"
        );
        
        mockMvc.perform(post("/api/classroom/assessments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subject").value("MATH"))
                .andExpect(jsonPath("$.curriculumStandard").value("Common Core"))
                .andExpect(jsonPath("$.studentCount").value(3))
                .andExpect(jsonPath("$.recommendedAssessments").isArray())
                .andExpect(jsonPath("$.adaptationStrategies").exists());
    }
    
    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/classroom/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("classroom-integration"))
                .andExpect(jsonPath("$.features").exists());
    }
    
    @Test
    void testGetTeacherDashboard_WithGroupId() throws Exception {
        mockMvc.perform(get("/api/classroom/teacher-dashboard")
                .param("teacherEmail", "teacher@school.edu")
                .param("groupId", "123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.teacherEmail").value("teacher@school.edu"))
                .andExpect(jsonPath("$.classroomFeatures").exists())
                .andExpect(jsonPath("$.classroomFeatures.groupManagement").value(true))
                .andExpect(jsonPath("$.classroomFeatures.lessonPlanning").value(true))
                .andExpect(jsonPath("$.classroomFeatures.curriculumAlignment").value(true))
                .andExpect(jsonPath("$.classroomFeatures.systemIntegrations").value(true))
                .andExpect(jsonPath("$.availableIntegrations").isNumber());
    }
    
    @Test
    void testGetTeacherDashboard_MissingTeacherEmail() throws Exception {
        mockMvc.perform(get("/api/classroom/teacher-dashboard"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGenerateAssessmentRecommendations_MissingStudentIds() throws Exception {
        Map<String, Object> request = Map.of(
            "subject", "MATH",
            "curriculumStandard", "Common Core"
            // Missing studentIds
        );
        
        mockMvc.perform(post("/api/classroom/assessments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGenerateAssessmentRecommendations_MissingSubject() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "curriculumStandard", "Common Core"
            // Missing subject
        );
        
        mockMvc.perform(post("/api/classroom/assessments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGenerateAssessmentRecommendations_InvalidSubject() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "INVALID_SUBJECT",
            "curriculumStandard", "Common Core"
        );
        
        mockMvc.perform(post("/api/classroom/assessments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetGroupActivityRecommendations_MissingStudentIds() throws Exception {
        Map<String, Object> request = Map.of(
            "subject", "MATH"
            // Missing studentIds
        );
        
        mockMvc.perform(post("/api/classroom/group-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetGroupActivityRecommendations_MissingSubject() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L)
            // Missing subject
        );
        
        mockMvc.perform(post("/api/classroom/group-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetGroupActivityRecommendations_InvalidSubject() throws Exception {
        Map<String, Object> request = Map.of(
            "studentIds", Arrays.asList(1L, 2L, 3L),
            "subject", "INVALID_SUBJECT"
        );
        
        mockMvc.perform(post("/api/classroom/group-activities")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testConfigureIntegration_InvalidSystemName() throws Exception {
        when(classroomIntegrationService.configureIntegration(anyString(), anyMap()))
            .thenThrow(new IllegalArgumentException("Integration not found: InvalidSystem"));
        
        Map<String, String> config = Map.of(
            "apiEndpoint", "https://invalid.com/api",
            "clientId", "test-client-id"
        );
        
        mockMvc.perform(post("/api/classroom/integrations/InvalidSystem/configure")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(config)))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetCurriculumAlignment_MissingSubject() throws Exception {
        mockMvc.perform(get("/api/classroom/curriculum-alignment")
                .param("gradeLevel", "3")
                .param("curriculumStandard", "Common Core"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetCurriculumAlignment_MissingGradeLevel() throws Exception {
        mockMvc.perform(get("/api/classroom/curriculum-alignment")
                .param("subject", "MATH")
                .param("curriculumStandard", "Common Core"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGetCurriculumAlignment_InvalidSubject() throws Exception {
        mockMvc.perform(get("/api/classroom/curriculum-alignment")
                .param("subject", "INVALID_SUBJECT")
                .param("gradeLevel", "3")
                .param("curriculumStandard", "Common Core"))
                .andExpect(status().isBadRequest());
    }
}