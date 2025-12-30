package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.Subject;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO representing progress dashboard data for parents and teachers
 */
public class ProgressDashboard {
    
    private Long childId;
    private String childName;
    private Integer totalSessionsCompleted;
    private Integer totalTimeSpentMinutes;
    private Double overallAccuracyPercentage;
    private Double averageFocusScore;
    private Double averageEngagementScore;
    private Map<Subject, SubjectProgress> subjectProgress;
    private List<LearningMilestone> recentMilestones;
    private List<AttentionPattern> attentionPatterns;
    private LocalDateTime lastSessionDate;
    private Integer streakDays;
    private Map<String, Double> skillDevelopmentMetrics;
    
    // Constructors
    public ProgressDashboard() {}
    
    public ProgressDashboard(Long childId, String childName) {
        this.childId = childId;
        this.childName = childName;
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
    
    public Integer getTotalSessionsCompleted() {
        return totalSessionsCompleted;
    }
    
    public void setTotalSessionsCompleted(Integer totalSessionsCompleted) {
        this.totalSessionsCompleted = totalSessionsCompleted;
    }
    
    public Integer getTotalTimeSpentMinutes() {
        return totalTimeSpentMinutes;
    }
    
    public void setTotalTimeSpentMinutes(Integer totalTimeSpentMinutes) {
        this.totalTimeSpentMinutes = totalTimeSpentMinutes;
    }
    
    public Double getOverallAccuracyPercentage() {
        return overallAccuracyPercentage;
    }
    
    public void setOverallAccuracyPercentage(Double overallAccuracyPercentage) {
        this.overallAccuracyPercentage = overallAccuracyPercentage;
    }
    
    public Double getAverageFocusScore() {
        return averageFocusScore;
    }
    
    public void setAverageFocusScore(Double averageFocusScore) {
        this.averageFocusScore = averageFocusScore;
    }
    
    public Double getAverageEngagementScore() {
        return averageEngagementScore;
    }
    
    public void setAverageEngagementScore(Double averageEngagementScore) {
        this.averageEngagementScore = averageEngagementScore;
    }
    
    public Map<Subject, SubjectProgress> getSubjectProgress() {
        return subjectProgress;
    }
    
    public void setSubjectProgress(Map<Subject, SubjectProgress> subjectProgress) {
        this.subjectProgress = subjectProgress;
    }
    
    public List<LearningMilestone> getRecentMilestones() {
        return recentMilestones;
    }
    
    public void setRecentMilestones(List<LearningMilestone> recentMilestones) {
        this.recentMilestones = recentMilestones;
    }
    
    public List<AttentionPattern> getAttentionPatterns() {
        return attentionPatterns;
    }
    
    public void setAttentionPatterns(List<AttentionPattern> attentionPatterns) {
        this.attentionPatterns = attentionPatterns;
    }
    
    public LocalDateTime getLastSessionDate() {
        return lastSessionDate;
    }
    
    public void setLastSessionDate(LocalDateTime lastSessionDate) {
        this.lastSessionDate = lastSessionDate;
    }
    
    public Integer getStreakDays() {
        return streakDays;
    }
    
    public void setStreakDays(Integer streakDays) {
        this.streakDays = streakDays;
    }
    
    public Map<String, Double> getSkillDevelopmentMetrics() {
        return skillDevelopmentMetrics;
    }
    
    public void setSkillDevelopmentMetrics(Map<String, Double> skillDevelopmentMetrics) {
        this.skillDevelopmentMetrics = skillDevelopmentMetrics;
    }
}