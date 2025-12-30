package com.adaptivelearning.progress.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO representing a classroom group
 */
public class ClassroomGroup {
    private Long id;
    private String groupName;
    private String teacherEmail;
    private String teacherName;
    private List<Long> studentIds;
    private String gradeLevel;
    private String description;
    private LocalDateTime createdAt;
    private boolean active;
    
    public ClassroomGroup() {}
    
    public ClassroomGroup(Long id, String groupName, String teacherEmail) {
        this.id = id;
        this.groupName = groupName;
        this.teacherEmail = teacherEmail;
        this.active = true;
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getGroupName() {
        return groupName;
    }
    
    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }
    
    public String getTeacherEmail() {
        return teacherEmail;
    }
    
    public void setTeacherEmail(String teacherEmail) {
        this.teacherEmail = teacherEmail;
    }
    
    public String getTeacherName() {
        return teacherName;
    }
    
    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }
    
    public List<Long> getStudentIds() {
        return studentIds;
    }
    
    public void setStudentIds(List<Long> studentIds) {
        this.studentIds = studentIds;
    }
    
    public String getGradeLevel() {
        return gradeLevel;
    }
    
    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
}
