package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.models.enums.DifficultyLevel;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO representing a lesson plan with adaptive recommendations
 */
public class LessonPlan {
    private Long id;
    private String title;
    private String description;
    private Subject subject;
    private String gradeLevel;
    private DifficultyLevel baseDifficulty;
    private List<String> learningObjectives;
    private List<ActivityRecommendation> recommendedActivities;
    private Map<String, Object> adaptationStrategies;
    private String curriculumStandard;
    private Integer estimatedDurationMinutes;
    private List<String> requiredMaterials;
    private Map<String, String> assessmentCriteria;
    private LocalDateTime createdAt;
    private String createdBy;
    
    public LessonPlan() {
        this.createdAt = LocalDateTime.now();
    }
    
    public LessonPlan(String title, Subject subject, String gradeLevel) {
        this();
        this.title = title;
        this.subject = subject;
        this.gradeLevel = gradeLevel;
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
    }
    
    public String getGradeLevel() {
        return gradeLevel;
    }
    
    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
    
    public DifficultyLevel getBaseDifficulty() {
        return baseDifficulty;
    }
    
    public void setBaseDifficulty(DifficultyLevel baseDifficulty) {
        this.baseDifficulty = baseDifficulty;
    }
    
    public List<String> getLearningObjectives() {
        return learningObjectives;
    }
    
    public void setLearningObjectives(List<String> learningObjectives) {
        this.learningObjectives = learningObjectives;
    }
    
    public List<ActivityRecommendation> getRecommendedActivities() {
        return recommendedActivities;
    }
    
    public void setRecommendedActivities(List<ActivityRecommendation> recommendedActivities) {
        this.recommendedActivities = recommendedActivities;
    }
    
    public Map<String, Object> getAdaptationStrategies() {
        return adaptationStrategies;
    }
    
    public void setAdaptationStrategies(Map<String, Object> adaptationStrategies) {
        this.adaptationStrategies = adaptationStrategies;
    }
    
    public String getCurriculumStandard() {
        return curriculumStandard;
    }
    
    public void setCurriculumStandard(String curriculumStandard) {
        this.curriculumStandard = curriculumStandard;
    }
    
    public Integer getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }
    
    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }
    
    public List<String> getRequiredMaterials() {
        return requiredMaterials;
    }
    
    public void setRequiredMaterials(List<String> requiredMaterials) {
        this.requiredMaterials = requiredMaterials;
    }
    
    public Map<String, String> getAssessmentCriteria() {
        return assessmentCriteria;
    }
    
    public void setAssessmentCriteria(Map<String, String> assessmentCriteria) {
        this.assessmentCriteria = assessmentCriteria;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
}