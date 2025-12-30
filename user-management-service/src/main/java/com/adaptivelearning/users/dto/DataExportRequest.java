package com.adaptivelearning.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for requesting data export with anonymization options
 */
public class DataExportRequest {
    
    @NotNull(message = "Child ID is required")
    private Long childId;
    
    @NotBlank(message = "Requester email is required")
    private String requestedBy;
    
    @NotBlank(message = "Export type is required")
    private String exportType; // "ANONYMIZED", "PARENTAL", "EDUCATIONAL"
    
    private Boolean includeSensoryData = true;
    private Boolean includeLearningData = true;
    private Boolean includeBehavioralData = true;
    private Boolean includeProgressData = true;
    
    private String purpose; // Purpose of the export for audit trail
    private String recipientOrganization; // If sharing with external organization
    
    // Constructors
    public DataExportRequest() {}
    
    public DataExportRequest(Long childId, String requestedBy, String exportType) {
        this.childId = childId;
        this.requestedBy = requestedBy;
        this.exportType = exportType;
    }
    
    // Getters and Setters
    public Long getChildId() {
        return childId;
    }
    
    public void setChildId(Long childId) {
        this.childId = childId;
    }
    
    public String getRequestedBy() {
        return requestedBy;
    }
    
    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }
    
    public String getExportType() {
        return exportType;
    }
    
    public void setExportType(String exportType) {
        this.exportType = exportType;
    }
    
    public Boolean getIncludeSensoryData() {
        return includeSensoryData;
    }
    
    public void setIncludeSensoryData(Boolean includeSensoryData) {
        this.includeSensoryData = includeSensoryData;
    }
    
    public Boolean getIncludeLearningData() {
        return includeLearningData;
    }
    
    public void setIncludeLearningData(Boolean includeLearningData) {
        this.includeLearningData = includeLearningData;
    }
    
    public Boolean getIncludeBehavioralData() {
        return includeBehavioralData;
    }
    
    public void setIncludeBehavioralData(Boolean includeBehavioralData) {
        this.includeBehavioralData = includeBehavioralData;
    }
    
    public Boolean getIncludeProgressData() {
        return includeProgressData;
    }
    
    public void setIncludeProgressData(Boolean includeProgressData) {
        this.includeProgressData = includeProgressData;
    }
    
    public String getPurpose() {
        return purpose;
    }
    
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    
    public String getRecipientOrganization() {
        return recipientOrganization;
    }
    
    public void setRecipientOrganization(String recipientOrganization) {
        this.recipientOrganization = recipientOrganization;
    }
}