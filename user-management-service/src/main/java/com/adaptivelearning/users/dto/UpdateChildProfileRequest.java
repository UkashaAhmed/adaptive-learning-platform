package com.adaptivelearning.users.dto;

import com.adaptivelearning.models.enums.Neurodivergence;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.util.Set;

/**
 * DTO for updating an existing child profile
 */
public class UpdateChildProfileRequest {
    
    private String firstName;
    
    private String lastName;
    
    @Min(value = 5, message = "Age must be at least 5")
    @Max(value = 14, message = "Age must be at most 14")
    private Integer age;
    
    private Set<Neurodivergence> neurodivergences;
    
    private String parentEmail;
    
    private String teacherEmail;
    
    private String notes;
    
    private Boolean active;
    
    // Constructors
    public UpdateChildProfileRequest() {}
    
    // Getters and Setters
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public Set<Neurodivergence> getNeurodivergences() {
        return neurodivergences;
    }
    
    public void setNeurodivergences(Set<Neurodivergence> neurodivergences) {
        this.neurodivergences = neurodivergences;
    }
    
    public String getParentEmail() {
        return parentEmail;
    }
    
    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }
    
    public String getTeacherEmail() {
        return teacherEmail;
    }
    
    public void setTeacherEmail(String teacherEmail) {
        this.teacherEmail = teacherEmail;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public Boolean getActive() {
        return active;
    }
    
    public void setActive(Boolean active) {
        this.active = active;
    }
}