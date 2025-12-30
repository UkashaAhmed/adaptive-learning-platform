package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.Subject;

/**
 * DTO representing progress in a specific subject
 */
public class SubjectProgress {
    
    private Subject subject;
    private Integer sessionsCompleted;
    private Integer timeSpentMinutes;
    private Double accuracyPercentage;
    private Double improvementRate;
    private String currentLevel;
    private Integer tasksCompleted;
    private Integer totalTasks;
    
    // Constructors
    public SubjectProgress() {}
    
    public SubjectProgress(Subject subject) {
        this.subject = subject;
    }
    
    // Getters and Setters
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
    }
    
    public Integer getSessionsCompleted() {
        return sessionsCompleted;
    }
    
    public void setSessionsCompleted(Integer sessionsCompleted) {
        this.sessionsCompleted = sessionsCompleted;
    }
    
    public Integer getTimeSpentMinutes() {
        return timeSpentMinutes;
    }
    
    public void setTimeSpentMinutes(Integer timeSpentMinutes) {
        this.timeSpentMinutes = timeSpentMinutes;
    }
    
    public Double getAccuracyPercentage() {
        return accuracyPercentage;
    }
    
    public void setAccuracyPercentage(Double accuracyPercentage) {
        this.accuracyPercentage = accuracyPercentage;
    }
    
    public Double getImprovementRate() {
        return improvementRate;
    }
    
    public void setImprovementRate(Double improvementRate) {
        this.improvementRate = improvementRate;
    }
    
    public String getCurrentLevel() {
        return currentLevel;
    }
    
    public void setCurrentLevel(String currentLevel) {
        this.currentLevel = currentLevel;
    }
    
    public Integer getTasksCompleted() {
        return tasksCompleted;
    }
    
    public void setTasksCompleted(Integer tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }
    
    public Integer getTotalTasks() {
        return totalTasks;
    }
    
    public void setTotalTasks(Integer totalTasks) {
        this.totalTasks = totalTasks;
    }
}