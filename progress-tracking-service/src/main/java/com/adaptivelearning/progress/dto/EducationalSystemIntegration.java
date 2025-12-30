package com.adaptivelearning.progress.dto;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO representing educational system integration configuration
 */
public class EducationalSystemIntegration {
    private String systemName;
    private String systemType; // LMS, SIS, Assessment Platform, etc.
    private String apiEndpoint;
    private Map<String, String> authenticationConfig;
    private Map<String, Object> dataMapping;
    private boolean active;
    private LocalDateTime lastSync;
    private String syncStatus;
    private Map<String, Object> supportedFeatures;
    private String version;
    
    public EducationalSystemIntegration() {}
    
    public EducationalSystemIntegration(String systemName, String systemType) {
        this.systemName = systemName;
        this.systemType = systemType;
        this.active = false;
        this.syncStatus = "NOT_CONFIGURED";
    }
    
    // Getters and setters
    public String getSystemName() {
        return systemName;
    }
    
    public void setSystemName(String systemName) {
        this.systemName = systemName;
    }
    
    public String getSystemType() {
        return systemType;
    }
    
    public void setSystemType(String systemType) {
        this.systemType = systemType;
    }
    
    public String getApiEndpoint() {
        return apiEndpoint;
    }
    
    public void setApiEndpoint(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
    }
    
    public Map<String, String> getAuthenticationConfig() {
        return authenticationConfig;
    }
    
    public void setAuthenticationConfig(Map<String, String> authenticationConfig) {
        this.authenticationConfig = authenticationConfig;
    }
    
    public Map<String, Object> getDataMapping() {
        return dataMapping;
    }
    
    public void setDataMapping(Map<String, Object> dataMapping) {
        this.dataMapping = dataMapping;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public LocalDateTime getLastSync() {
        return lastSync;
    }
    
    public void setLastSync(LocalDateTime lastSync) {
        this.lastSync = lastSync;
    }
    
    public String getSyncStatus() {
        return syncStatus;
    }
    
    public void setSyncStatus(String syncStatus) {
        this.syncStatus = syncStatus;
    }
    
    public Map<String, Object> getSupportedFeatures() {
        return supportedFeatures;
    }
    
    public void setSupportedFeatures(Map<String, Object> supportedFeatures) {
        this.supportedFeatures = supportedFeatures;
    }
    
    public String getVersion() {
        return version;
    }
    
    public void setVersion(String version) {
        this.version = version;
    }
}