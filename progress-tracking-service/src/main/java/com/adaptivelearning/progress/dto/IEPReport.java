package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.Subject;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO representing IEP-compatible progress reports
 */
public class IEPReport {
    
    private Long childId;
    private String childName;
    private LocalDateTime reportPeriodStart;
    private LocalDateTime reportPeriodEnd;
    private LocalDateTime generatedDate;
    private Map<Subject, SubjectProgress> subjectPerformance;
    private List<String> goalsAchieved;
    private List<String> areasForImprovement;
    private List<String> accommodationsUsed;
    private List<String> behavioralObservations;
    private List<String> recommendedStrategies;
    private Map<String, String> assessmentResults;
    private String overallProgress;
    private String teacherNotes;
    private String parentNotes;
    
    // Constructors
    public IEPReport() {
        this.generatedDate = LocalDateTime.now();
    }
    
    public IEPReport(Long childId, String childName, LocalDateTime reportPeriodStart, LocalDateTime reportPeriodEnd) {
        this();
        this.childId = childId;
        this.childName = childName;
        this.reportPeriodStart = reportPeriodStart;
        this.reportPeriodEnd = reportPeriodEnd;
    }
    
    // Getters and Setters
    public Long getChildId() {
        return childId;
    }
    
    public void setChildId(Long childId) {
        this.childId = childId;
    }
    
    public String getChildName() {
        return childName;
    }
    
    public void setChildName(String childName) {
        this.childName = childName;
    }
    
    public LocalDateTime getReportPeriodStart() {
        return reportPeriodStart;
    }
    
    public void setReportPeriodStart(LocalDateTime reportPeriodStart) {
        this.reportPeriodStart = reportPeriodStart;
    }
    
    public LocalDateTime getReportPeriodEnd() {
        return reportPeriodEnd;
    }
    
    public void setReportPeriodEnd(LocalDateTime reportPeriodEnd) {
        this.reportPeriodEnd = reportPeriodEnd;
    }
    
    public LocalDateTime getGeneratedDate() {
        return generatedDate;
    }
    
    public void setGeneratedDate(LocalDateTime generatedDate) {
        this.generatedDate = generatedDate;
    }
    
    public Map<Subject, SubjectProgress> getSubjectPerformance() {
        return subjectPerformance;
    }
    
    public void setSubjectPerformance(Map<Subject, SubjectProgress> subjectPerformance) {
        this.subjectPerformance = subjectPerformance;
    }
    
    public List<String> getGoalsAchieved() {
        return goalsAchieved;
    }
    
    public void setGoalsAchieved(List<String> goalsAchieved) {
        this.goalsAchieved = goalsAchieved;
    }
    
    public List<String> getAreasForImprovement() {
        return areasForImprovement;
    }
    
    public void setAreasForImprovement(List<String> areasForImprovement) {
        this.areasForImprovement = areasForImprovement;
    }
    
    public List<String> getAccommodationsUsed() {
        return accommodationsUsed;
    }
    
    public void setAccommodationsUsed(List<String> accommodationsUsed) {
        this.accommodationsUsed = accommodationsUsed;
    }
    
    public List<String> getBehavioralObservations() {
        return behavioralObservations;
    }
    
    public void setBehavioralObservations(List<String> behavioralObservations) {
        this.behavioralObservations = behavioralObservations;
    }
    
    public List<String> getRecommendedStrategies() {
        return recommendedStrategies;
    }
    
    public void setRecommendedStrategies(List<String> recommendedStrategies) {
        this.recommendedStrategies = recommendedStrategies;
    }
    
    public Map<String, String> getAssessmentResults() {
        return assessmentResults;
    }
    
    public void setAssessmentResults(Map<String, String> assessmentResults) {
        this.assessmentResults = assessmentResults;
    }
    
    public String getOverallProgress() {
        return overallProgress;
    }
    
    public void setOverallProgress(String overallProgress) {
        this.overallProgress = overallProgress;
    }
    
    public String getTeacherNotes() {
        return teacherNotes;
    }
    
    public void setTeacherNotes(String teacherNotes) {
        this.teacherNotes = teacherNotes;
    }
    
    public String getParentNotes() {
        return parentNotes;
    }
    
    public void setParentNotes(String parentNotes) {
        this.parentNotes = parentNotes;
    }
}