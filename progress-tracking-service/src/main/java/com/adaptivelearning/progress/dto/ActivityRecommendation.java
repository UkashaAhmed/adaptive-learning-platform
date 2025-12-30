package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.DifficultyLevel;
import com.adaptivelearning.models.enums.Neurodivergence;

import java.util.List;
import java.util.Map;

/**
 * DTO representing an activity recommendation for lesson planning
 */
public class ActivityRecommendation {
    private String activityId;
    private String title;
    private String description;
    private DifficultyLevel difficulty;
    private Integer estimatedDurationMinutes;
    private List<Neurodivergence> optimizedFor;
    private Map<String, Object> adaptationOptions;
    private List<String> learningObjectives;
    private String activityType;
    private Double confidenceScore;
    private String rationale;
    
    public ActivityRecommendation() {}
    
    public ActivityRecommendation(String activityId, String title, String description) {
        this.activityId = activityId;
        this.title = title;
        this.description = description;
    }
    
    // Getters and setters
    public String getActivityId() {
        return activityId;
    }
    
    public void setActivityId(String activityId) {
        this.activityId = activityId;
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
    
    public DifficultyLevel getDifficulty() {
        return difficulty;
    }
    
    public void setDifficulty(DifficultyLevel difficulty) {
        this.difficulty = difficulty;
    }
    
    public Integer getEstimatedDurationMinutes() {
        return estimatedDurationMinutes;
    }
    
    public void setEstimatedDurationMinutes(Integer estimatedDurationMinutes) {
        this.estimatedDurationMinutes = estimatedDurationMinutes;
    }
    
    public List<Neurodivergence> getOptimizedFor() {
        return optimizedFor;
    }
    
    public void setOptimizedFor(List<Neurodivergence> optimizedFor) {
        this.optimizedFor = optimizedFor;
    }
    
    public Map<String, Object> getAdaptationOptions() {
        return adaptationOptions;
    }
    
    public void setAdaptationOptions(Map<String, Object> adaptationOptions) {
        this.adaptationOptions = adaptationOptions;
    }
    
    public List<String> getLearningObjectives() {
        return learningObjectives;
    }
    
    public void setLearningObjectives(List<String> learningObjectives) {
        this.learningObjectives = learningObjectives;
    }
    
    public String getActivityType() {
        return activityType;
    }
    
    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
    
    public Double getConfidenceScore() {
        return confidenceScore;
    }
    
    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
    
    public String getRationale() {
        return rationale;
    }
    
    public void setRationale(String rationale) {
        this.rationale = rationale;
    }
}