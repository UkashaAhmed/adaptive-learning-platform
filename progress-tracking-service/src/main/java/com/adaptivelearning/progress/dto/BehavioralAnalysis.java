package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.BehavioralEventType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO representing behavioral analysis results
 */
public class BehavioralAnalysis {
    
    private Long childId;
    private LocalDateTime analysisDate;
    private Map<BehavioralEventType, Integer> eventFrequency;
    private List<String> identifiedPatterns;
    private List<String> recommendations;
    private Double overallEngagementTrend;
    private Double attentionSpanTrend;
    private Double frustrationLevel;
    private List<String> triggerEvents;
    private List<String> successFactors;
    private Map<String, Double> adaptationEffectiveness;
    
    // Constructors
    public BehavioralAnalysis() {
        this.analysisDate = LocalDateTime.now();
    }
    
    public BehavioralAnalysis(Long childId) {
        this();
        this.childId = childId;
    }
    
    // Getters and Setters
    public Long getChildId() {
        return childId;
    }
    
    public void setChildId(Long childId) {
        this.childId = childId;
    }
    
    public LocalDateTime getAnalysisDate() {
        return analysisDate;
    }
    
    public void setAnalysisDate(LocalDateTime analysisDate) {
        this.analysisDate = analysisDate;
    }
    
    public Map<BehavioralEventType, Integer> getEventFrequency() {
        return eventFrequency;
    }
    
    public void setEventFrequency(Map<BehavioralEventType, Integer> eventFrequency) {
        this.eventFrequency = eventFrequency;
    }
    
    public List<String> getIdentifiedPatterns() {
        return identifiedPatterns;
    }
    
    public void setIdentifiedPatterns(List<String> identifiedPatterns) {
        this.identifiedPatterns = identifiedPatterns;
    }
    
    public List<String> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
    
    public Double getOverallEngagementTrend() {
        return overallEngagementTrend;
    }
    
    public void setOverallEngagementTrend(Double overallEngagementTrend) {
        this.overallEngagementTrend = overallEngagementTrend;
    }
    
    public Double getAttentionSpanTrend() {
        return attentionSpanTrend;
    }
    
    public void setAttentionSpanTrend(Double attentionSpanTrend) {
        this.attentionSpanTrend = attentionSpanTrend;
    }
    
    public Double getFrustrationLevel() {
        return frustrationLevel;
    }
    
    public void setFrustrationLevel(Double frustrationLevel) {
        this.frustrationLevel = frustrationLevel;
    }
    
    public List<String> getTriggerEvents() {
        return triggerEvents;
    }
    
    public void setTriggerEvents(List<String> triggerEvents) {
        this.triggerEvents = triggerEvents;
    }
    
    public List<String> getSuccessFactors() {
        return successFactors;
    }
    
    public void setSuccessFactors(List<String> successFactors) {
        this.successFactors = successFactors;
    }
    
    public Map<String, Double> getAdaptationEffectiveness() {
        return adaptationEffectiveness;
    }
    
    public void setAdaptationEffectiveness(Map<String, Double> adaptationEffectiveness) {
        this.adaptationEffectiveness = adaptationEffectiveness;
    }
}