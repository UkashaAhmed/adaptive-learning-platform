package com.adaptivelearning.progress.dto;

import java.util.List;
import java.util.Map;

/**
 * DTO representing curriculum alignment information
 */
public class CurriculumAlignment {
    private String curriculumStandard;
    private String standardCode;
    private String standardDescription;
    private String gradeLevel;
    private List<String> alignedObjectives;
    private Map<String, Object> assessmentCriteria;
    private Double alignmentScore;
    private List<String> suggestedActivities;
    private Map<String, String> adaptationGuidelines;
    
    public CurriculumAlignment() {}
    
    public CurriculumAlignment(String curriculumStandard, String standardCode, String gradeLevel) {
        this.curriculumStandard = curriculumStandard;
        this.standardCode = standardCode;
        this.gradeLevel = gradeLevel;
    }
    
    // Getters and setters
    public String getCurriculumStandard() {
        return curriculumStandard;
    }
    
    public void setCurriculumStandard(String curriculumStandard) {
        this.curriculumStandard = curriculumStandard;
    }
    
    public String getStandardCode() {
        return standardCode;
    }
    
    public void setStandardCode(String standardCode) {
        this.standardCode = standardCode;
    }
    
    public String getStandardDescription() {
        return standardDescription;
    }
    
    public void setStandardDescription(String standardDescription) {
        this.standardDescription = standardDescription;
    }
    
    public String getGradeLevel() {
        return gradeLevel;
    }
    
    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
    
    public List<String> getAlignedObjectives() {
        return alignedObjectives;
    }
    
    public void setAlignedObjectives(List<String> alignedObjectives) {
        this.alignedObjectives = alignedObjectives;
    }
    
    public Map<String, Object> getAssessmentCriteria() {
        return assessmentCriteria;
    }
    
    public void setAssessmentCriteria(Map<String, Object> assessmentCriteria) {
        this.assessmentCriteria = assessmentCriteria;
    }
    
    public Double getAlignmentScore() {
        return alignmentScore;
    }
    
    public void setAlignmentScore(Double alignmentScore) {
        this.alignmentScore = alignmentScore;
    }
    
    public List<String> getSuggestedActivities() {
        return suggestedActivities;
    }
    
    public void setSuggestedActivities(List<String> suggestedActivities) {
        this.suggestedActivities = suggestedActivities;
    }
    
    public Map<String, String> getAdaptationGuidelines() {
        return adaptationGuidelines;
    }
    
    public void setAdaptationGuidelines(Map<String, String> adaptationGuidelines) {
        this.adaptationGuidelines = adaptationGuidelines;
    }
}