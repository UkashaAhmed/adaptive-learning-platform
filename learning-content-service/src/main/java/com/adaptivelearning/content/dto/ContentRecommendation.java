package com.adaptivelearning.content.dto;

import com.adaptivelearning.models.document.LearningModule;
import com.adaptivelearning.models.enums.DifficultyLevel;

import java.util.List;
import java.util.Map;

/**
 * DTO for content recommendations based on child's profile and behavior
 */
public class ContentRecommendation {

    private Long childId;
    
    private List<LearningModule> recommendedModules;
    
    private DifficultyLevel suggestedDifficulty;
    
    private Map<String, Object> adaptationSuggestions;
    
    private String reasoningExplanation;
    
    private Double confidenceScore;
    
    private List<String> focusAreas;
    
    private Integer recommendedSessionDurationMinutes;
    
    private Boolean breakRecommended;
    
    private String nextBestAction;

    // Constructors
    public ContentRecommendation() {}

    public ContentRecommendation(Long childId, List<LearningModule> recommendedModules) {
        this.childId = childId;
        this.recommendedModules = recommendedModules;
    }

    // Getters and Setters
    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public List<LearningModule> getRecommendedModules() {
        return recommendedModules;
    }

    public void setRecommendedModules(List<LearningModule> recommendedModules) {
        this.recommendedModules = recommendedModules;
    }

    public DifficultyLevel getSuggestedDifficulty() {
        return suggestedDifficulty;
    }

    public void setSuggestedDifficulty(DifficultyLevel suggestedDifficulty) {
        this.suggestedDifficulty = suggestedDifficulty;
    }

    public Map<String, Object> getAdaptationSuggestions() {
        return adaptationSuggestions;
    }

    public void setAdaptationSuggestions(Map<String, Object> adaptationSuggestions) {
        this.adaptationSuggestions = adaptationSuggestions;
    }

    public String getReasoningExplanation() {
        return reasoningExplanation;
    }

    public void setReasoningExplanation(String reasoningExplanation) {
        this.reasoningExplanation = reasoningExplanation;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public List<String> getFocusAreas() {
        return focusAreas;
    }

    public void setFocusAreas(List<String> focusAreas) {
        this.focusAreas = focusAreas;
    }

    public Integer getRecommendedSessionDurationMinutes() {
        return recommendedSessionDurationMinutes;
    }

    public void setRecommendedSessionDurationMinutes(Integer recommendedSessionDurationMinutes) {
        this.recommendedSessionDurationMinutes = recommendedSessionDurationMinutes;
    }

    public Boolean getBreakRecommended() {
        return breakRecommended;
    }

    public void setBreakRecommended(Boolean breakRecommended) {
        this.breakRecommended = breakRecommended;
    }

    public String getNextBestAction() {
        return nextBestAction;
    }

    public void setNextBestAction(String nextBestAction) {
        this.nextBestAction = nextBestAction;
    }
}