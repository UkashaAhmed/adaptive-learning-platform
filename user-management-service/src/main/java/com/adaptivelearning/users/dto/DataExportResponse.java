package com.adaptivelearning.users.dto;

import java.time.LocalDateTime;

/**
 * DTO for data export response containing anonymized data
 */
public class DataExportResponse {
    
    private String exportId;
    private Long childId;
    private String exportType;
    private AnonymizedChildData anonymizedData;
    private LocalDateTime exportDate;
    private String requestedBy;
    private String status = "COMPLETED";
    
    // Constructors
    public DataExportResponse() {}
    
    // Getters and Setters
    public String getExportId() {
        return exportId;
    }
    
    public void setExportId(String exportId) {
        this.exportId = exportId;
    }
    
    public Long getChildId() {
        return childId;
    }
    
    public void setChildId(Long childId) {
        this.childId = childId;
    }
    
    public String getExportType() {
        return exportType;
    }
    
    public void setExportType(String exportType) {
        this.exportType = exportType;
    }
    
    public AnonymizedChildData getAnonymizedData() {
        return anonymizedData;
    }
    
    public void setAnonymizedData(AnonymizedChildData anonymizedData) {
        this.anonymizedData = anonymizedData;
    }
    
    public LocalDateTime getExportDate() {
        return exportDate;
    }
    
    public void setExportDate(LocalDateTime exportDate) {
        this.exportDate = exportDate;
    }
    
    public String getRequestedBy() {
        return requestedBy;
    }
    
    public void setRequestedBy(String requestedBy) {
        this.requestedBy = requestedBy;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
}