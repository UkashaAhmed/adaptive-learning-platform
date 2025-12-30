package com.adaptivelearning.progress.dto;

import com.adaptivelearning.models.enums.Subject;

import java.time.LocalDateTime;

/**
 * DTO representing a learning milestone achieved by a child
 */
public class LearningMilestone {
    
    private String title;
    private String description;
    private Subject subject;
    private LocalDateTime achievedDate;
    private String category;
    private Double scoreAchieved;
    private String badgeIcon;
    
    // Constructors
    public LearningMilestone() {}
    
    public LearningMilestone(String title, String description, Subject subject) {
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.achievedDate = LocalDateTime.now();
    }
    
    // Getters and Setters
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
    
    public Subject getSubject() {
        return subject;
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
    }
    
    public LocalDateTime getAchievedDate() {
        return achievedDate;
    }
    
    public void setAchievedDate(LocalDateTime achievedDate) {
        this.achievedDate = achievedDate;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public Double getScoreAchieved() {
        return scoreAchieved;
    }
    
    public void setScoreAchieved(Double scoreAchieved) {
        this.scoreAchieved = scoreAchieved;
    }
    
    public String getBadgeIcon() {
        return badgeIcon;
    }
    
    public void setBadgeIcon(String badgeIcon) {
        this.badgeIcon = badgeIcon;
    }
}