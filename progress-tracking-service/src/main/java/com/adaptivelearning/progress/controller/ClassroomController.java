package com.adaptivelearning.progress.controller;

import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.progress.dto.*;
import com.adaptivelearning.progress.service.ClassroomIntegrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for classroom management and educational system integration
 */
@RestController
@RequestMapping("/api/classroom")
@CrossOrigin(origins = "*")
public class ClassroomController {
    
    @Autowired
    private ClassroomIntegrationService classroomIntegrationService;
    
    /**
     * Create a new classroom group
     */
    @PostMapping("/groups")
    public ResponseEntity<ClassroomGroup> createClassroomGroup(@RequestBody Map<String, Object> request) {
        try {
            String groupName = (String) request.get("groupName");
            String teacherEmail = (String) request.get("teacherEmail");
            String teacherName = (String) request.get("teacherName");
            String gradeLevel = (String) request.get("gradeLevel");
            
            if (groupName == null || teacherEmail == null) {
                return ResponseEntity.badRequest().build();
            }
            
            ClassroomGroup group = classroomIntegrationService.createClassroomGroup(
                groupName, teacherEmail, teacherName, gradeLevel);
            
            return ResponseEntity.ok(group);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Add students to a classroom group
     */
    @PostMapping("/groups/{groupId}/students")
    public ResponseEntity<ClassroomGroup> addStudentsToGroup(
            @PathVariable("groupId") Long groupId, 
            @RequestBody Map<String, List<Long>> request) {
        try {
            List<Long> studentIds = request.get("studentIds");
            if (studentIds == null || studentIds.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            
            ClassroomGroup group = classroomIntegrationService.addStudentsToGroup(groupId, studentIds);
            return ResponseEntity.ok(group);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Generate lesson plan based on student profiles
     */
    @PostMapping("/lesson-plans")
    public ResponseEntity<LessonPlan> generateLessonPlan(@RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> studentIds = (List<Long>) request.get("studentIds");
            String subjectStr = (String) request.get("subject");
            String gradeLevel = (String) request.get("gradeLevel");
            @SuppressWarnings("unchecked")
            List<String> learningObjectives = (List<String>) request.get("learningObjectives");
            
            if (studentIds == null || subjectStr == null || gradeLevel == null) {
                return ResponseEntity.badRequest().build();
            }
            
            Subject subject = Subject.valueOf(subjectStr.toUpperCase());
            
            LessonPlan lessonPlan = classroomIntegrationService.generateLessonPlan(
                studentIds, subject, gradeLevel, learningObjectives);
            
            return ResponseEntity.ok(lessonPlan);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get curriculum alignment information
     */
    @GetMapping("/curriculum-alignment")
    public ResponseEntity<List<CurriculumAlignment>> getCurriculumAlignment(
            @RequestParam("subject") String subject,
            @RequestParam("gradeLevel") String gradeLevel,
            @RequestParam(value = "curriculumStandard", defaultValue = "Common Core") String curriculumStandard) {
        try {
            Subject subjectEnum = Subject.valueOf(subject.toUpperCase());
            List<CurriculumAlignment> alignments = classroomIntegrationService.getCurriculumAlignment(
                subjectEnum, gradeLevel, curriculumStandard);
            
            return ResponseEntity.ok(alignments);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get available educational system integrations
     */
    @GetMapping("/integrations")
    public ResponseEntity<List<EducationalSystemIntegration>> getAvailableIntegrations() {
        try {
            List<EducationalSystemIntegration> integrations = classroomIntegrationService.getAvailableIntegrations();
            return ResponseEntity.ok(integrations);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Configure an educational system integration
     */
    @PostMapping("/integrations/{systemName}/configure")
    public ResponseEntity<EducationalSystemIntegration> configureIntegration(
            @PathVariable("systemName") String systemName,
            @RequestBody Map<String, String> config) {
        try {
            EducationalSystemIntegration integration = classroomIntegrationService.configureIntegration(
                systemName, config);
            
            return ResponseEntity.ok(integration);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get group activity recommendations for classroom scenarios
     */
    @PostMapping("/group-activities")
    public ResponseEntity<List<ActivityRecommendation>> getGroupActivityRecommendations(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> studentIds = (List<Long>) request.get("studentIds");
            String subjectStr = (String) request.get("subject");
            
            if (studentIds == null || subjectStr == null) {
                return ResponseEntity.badRequest().build();
            }
            
            Subject subject = Subject.valueOf(subjectStr.toUpperCase());
            
            List<ActivityRecommendation> recommendations = classroomIntegrationService.getGroupActivityRecommendations(
                studentIds, subject);
            
            return ResponseEntity.ok(recommendations);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Get teacher dashboard with classroom management features
     */
    @GetMapping("/teacher-dashboard")
    public ResponseEntity<Map<String, Object>> getTeacherDashboard(
            @RequestParam("teacherEmail") String teacherEmail,
            @RequestParam(value = "groupId", required = false) Long groupId) {
        try {
            // This would integrate with the existing teacher dashboard from ProgressService
            // and add classroom-specific features
            Map<String, Object> dashboard = Map.of(
                "teacherEmail", teacherEmail,
                "classroomFeatures", Map.of(
                    "groupManagement", true,
                    "lessonPlanning", true,
                    "curriculumAlignment", true,
                    "systemIntegrations", true
                ),
                "availableIntegrations", classroomIntegrationService.getAvailableIntegrations().size(),
                "message", "Classroom dashboard with aggregated student data and management tools"
            );
            
            return ResponseEntity.ok(dashboard);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Generate curriculum-aligned assessment recommendations
     */
    @PostMapping("/assessments")
    public ResponseEntity<Map<String, Object>> generateAssessmentRecommendations(
            @RequestBody Map<String, Object> request) {
        try {
            @SuppressWarnings("unchecked")
            List<Long> studentIds = (List<Long>) request.get("studentIds");
            String subjectStr = (String) request.get("subject");
            String curriculumStandard = (String) request.getOrDefault("curriculumStandard", "Common Core");
            
            if (studentIds == null || subjectStr == null) {
                return ResponseEntity.badRequest().build();
            }
            
            Subject subject = Subject.valueOf(subjectStr.toUpperCase());
            
            // Generate assessment recommendations based on curriculum alignment
            Map<String, Object> assessmentRecommendations = Map.of(
                "subject", subject.name(),
                "curriculumStandard", curriculumStandard,
                "studentCount", studentIds.size(),
                "recommendedAssessments", List.of(
                    Map.of(
                        "type", "formative",
                        "title", "Quick Check: " + subject.name(),
                        "description", "Brief assessment to check understanding of key concepts",
                        "estimatedTime", 10,
                        "adaptiveFeatures", true
                    ),
                    Map.of(
                        "type", "summative",
                        "title", "Unit Assessment: " + subject.name(),
                        "description", "Comprehensive assessment aligned with curriculum standards",
                        "estimatedTime", 30,
                        "adaptiveFeatures", true
                    )
                ),
                "adaptationStrategies", Map.of(
                    "extendedTime", "Available for students who need it",
                    "alternativeFormats", "Text-to-speech, visual supports, simplified language",
                    "multipleAttempts", "Students can retake assessments with different question sets"
                )
            );
            
            return ResponseEntity.ok(assessmentRecommendations);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "classroom-integration",
            "features", "group-management,lesson-planning,curriculum-alignment,system-integration"
        ));
    }
}