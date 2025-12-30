package com.adaptivelearning.users.dto;

import com.adaptivelearning.models.enums.Neurodivergence;

import java.util.Set;

/**
 * DTO containing anonymized child data suitable for sharing
 */
public class AnonymizedChildData {
    
    private String anonymousId;
    private String firstName; // Only included for parental exports
    private Integer age; // Only included for parental exports
    private String ageRange; // For anonymized exports
    private Set<Neurodivergence> neurodivergences;
    
    private Object sensoryProfile; // Anonymized sensory preferences
    private Object learningSessionSummary; // Aggregated learning data
    private Object behavioralPatternSummary; // Behavioral pattern summaries
    private Object progressMetrics; // Progress statistics
    
    // Constructors
    public AnonymizedChildData() {}
    
    // Getters and Setters
    public String getAnonymousId() {
        return anonymousId;
    }
    
    public void setAnonymousId(String anonymousId) {
        this.anonymousId = anonymousId;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public String getAgeRange() {
        return ageRange;
    }
    
    public void setAgeRange(String ageRange) {
        this.ageRange = ageRange;
    }
    
    public Set<Neurodivergence> getNeurodivergences() {
        return neurodivergences;
    }
    
    public void setNeurodivergences(Set<Neurodivergence> neurodivergences) {
        this.neurodivergences = neurodivergences;
    }
    
    public Object getSensoryProfile() {
        return sensoryProfile;
    }
    
    public void setSensoryProfile(Object sensoryProfile) {
        this.sensoryProfile = sensoryProfile;
    }
    
    public Object getLearningSessionSummary() {
        return learningSessionSummary;
    }
    
    public void setLearningSessionSummary(Object learningSessionSummary) {
        this.learningSessionSummary = learningSessionSummary;
    }
    
    public Object getBehavioralPatternSummary() {
        return behavioralPatternSummary;
    }
    
    public void setBehavioralPatternSummary(Object behavioralPatternSummary) {
        this.behavioralPatternSummary = behavioralPatternSummary;
    }
    
    public Object getProgressMetrics() {
        return progressMetrics;
    }
    
    public void setProgressMetrics(Object progressMetrics) {
        this.progressMetrics = progressMetrics;
    }
}