package com.adaptivelearning.users.dto;

import com.adaptivelearning.models.enums.ConsentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for recording parental consent
 */
public class ConsentRequest {
    
    @NotNull(message = "Child ID is required")
    private Long childId;
    
    @NotBlank(message = "Parent email is required")
    @Email(message = "Valid email address is required")
    private String parentEmail;
    
    @NotNull(message = "Consent type is required")
    private ConsentType consentType;
    
    @NotNull(message = "Consent given status is required")
    private Boolean consentGiven;
    
    private String consentText;
    
    // Constructors
    public ConsentRequest() {}
    
    public ConsentRequest(Long childId, String parentEmail, ConsentType consentType, Boolean consentGiven) {
        this.childId = childId;
        this.parentEmail = parentEmail;
        this.consentType = consentType;
        this.consentGiven = consentGiven;
    }
    
    // Getters and Setters
    public Long getChildId() {
        return childId;
    }
    
    public void setChildId(Long childId) {
        this.childId = childId;
    }
    
    public String getParentEmail() {
        return parentEmail;
    }
    
    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }
    
    public ConsentType getConsentType() {
        return consentType;
    }
    
    public void setConsentType(ConsentType consentType) {
        this.consentType = consentType;
    }
    
    public Boolean getConsentGiven() {
        return consentGiven;
    }
    
    public void setConsentGiven(Boolean consentGiven) {
        this.consentGiven = consentGiven;
    }
    
    public String getConsentText() {
        return consentText;
    }
    
    public void setConsentText(String consentText) {
        this.consentText = consentText;
    }
}