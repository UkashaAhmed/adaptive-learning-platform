package com.adaptivelearning.progress.dto;

import java.time.LocalTime;
import java.util.List;

/**
 * DTO representing attention patterns and optimal learning times
 */
public class AttentionPattern {
    
    private LocalTime optimalStartTime;
    private LocalTime optimalEndTime;
    private Integer averageFocusDurationMinutes;
    private Double focusScore;
    private List<String> distractionTriggers;
    private List<String> engagementFactors;
    private String timeOfDay; // MORNING, AFTERNOON, EVENING
    private Integer sessionCount;
    
    // Constructors
    public AttentionPattern() {}
    
    public AttentionPattern(LocalTime optimalStartTime, LocalTime optimalEndTime, Integer averageFocusDurationMinutes) {
        this.optimalStartTime = optimalStartTime;
        this.optimalEndTime = optimalEndTime;
        this.averageFocusDurationMinutes = averageFocusDurationMinutes;
    }
    
    // Getters and Setters
    public LocalTime getOptimalStartTime() {
        return optimalStartTime;
    }
    
    public void setOptimalStartTime(LocalTime optimalStartTime) {
        this.optimalStartTime = optimalStartTime;
    }
    
    public LocalTime getOptimalEndTime() {
        return optimalEndTime;
    }
    
    public void setOptimalEndTime(LocalTime optimalEndTime) {
        this.optimalEndTime = optimalEndTime;
    }
    
    public Integer getAverageFocusDurationMinutes() {
        return averageFocusDurationMinutes;
    }
    
    public void setAverageFocusDurationMinutes(Integer averageFocusDurationMinutes) {
        this.averageFocusDurationMinutes = averageFocusDurationMinutes;
    }
    
    public Double getFocusScore() {
        return focusScore;
    }
    
    public void setFocusScore(Double focusScore) {
        this.focusScore = focusScore;
    }
    
    public List<String> getDistractionTriggers() {
        return distractionTriggers;
    }
    
    public void setDistractionTriggers(List<String> distractionTriggers) {
        this.distractionTriggers = distractionTriggers;
    }
    
    public List<String> getEngagementFactors() {
        return engagementFactors;
    }
    
    public void setEngagementFactors(List<String> engagementFactors) {
        this.engagementFactors = engagementFactors;
    }
    
    public String getTimeOfDay() {
        return timeOfDay;
    }
    
    public void setTimeOfDay(String timeOfDay) {
        this.timeOfDay = timeOfDay;
    }
    
    public Integer getSessionCount() {
        return sessionCount;
    }
    
    public void setSessionCount(Integer sessionCount) {
        this.sessionCount = sessionCount;
    }
}