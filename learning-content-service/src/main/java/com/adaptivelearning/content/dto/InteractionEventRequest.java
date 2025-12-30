package com.adaptivelearning.content.dto;

import com.adaptivelearning.models.enums.BehavioralEventType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for interaction event requests
 */
public class InteractionEventRequest {

    @NotNull
    private Long childId;

    @NotNull
    private String sessionId;

    @NotNull
    private BehavioralEventType eventType;

    private String learningModuleId;

    private String activityId;

    private Long durationMs;

    private Long responseTimeMs;

    private Double accuracy;

    private Map<String, Object> interactionData;

    private Map<String, Object> contextData;

    private LocalDateTime timestamp;

    // Constructors
    public InteractionEventRequest() {
        this.timestamp = LocalDateTime.now();
    }

    // Getters and Setters
    public Long getChildId() {
        return childId;
    }

    public void setChildId(Long childId) {
        this.childId = childId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public BehavioralEventType getEventType() {
        return eventType;
    }

    public void setEventType(BehavioralEventType eventType) {
        this.eventType = eventType;
    }

    public String getLearningModuleId() {
        return learningModuleId;
    }

    public void setLearningModuleId(String learningModuleId) {
        this.learningModuleId = learningModuleId;
    }

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public Long getDurationMs() {
        return durationMs;
    }

    public void setDurationMs(Long durationMs) {
        this.durationMs = durationMs;
    }

    public Long getResponseTimeMs() {
        return responseTimeMs;
    }

    public void setResponseTimeMs(Long responseTimeMs) {
        this.responseTimeMs = responseTimeMs;
    }

    public Double getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(Double accuracy) {
        this.accuracy = accuracy;
    }

    public Map<String, Object> getInteractionData() {
        return interactionData;
    }

    public void setInteractionData(Map<String, Object> interactionData) {
        this.interactionData = interactionData;
    }

    public Map<String, Object> getContextData() {
        return contextData;
    }

    public void setContextData(Map<String, Object> contextData) {
        this.contextData = contextData;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}