package com.adaptivelearning.users.controller;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import com.adaptivelearning.users.dto.ConsentRequest;
import com.adaptivelearning.users.dto.DataExportRequest;
import com.adaptivelearning.users.dto.DataExportResponse;
import com.adaptivelearning.users.service.DataExportService;
import com.adaptivelearning.users.service.DataPurgingService;
import com.adaptivelearning.users.service.PrivacyComplianceService;
import com.adaptivelearning.users.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for privacy compliance and data management operations
 */
@RestController
@RequestMapping("/api/privacy")
public class PrivacyController {
    
    private static final Logger logger = LoggerFactory.getLogger(PrivacyController.class);
    
    @Autowired
    private PrivacyComplianceService privacyComplianceService;
    
    @Autowired
    private DataExportService dataExportService;
    
    @Autowired
    private DataPurgingService dataPurgingService;
    
    @Autowired
    private UserService userService;
    
    /**
     * Record parental consent for a child
     */
    @PostMapping("/consent")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ADMIN')")
    public ResponseEntity<ParentalConsent> recordConsent(
            @Valid @RequestBody ConsentRequest request,
            HttpServletRequest httpRequest) {
        
        logger.info("Recording consent for child {} and type {}", request.getChildId(), request.getConsentType());
        
        ChildProfile child = userService.getChildProfile(request.getChildId());
        
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        ParentalConsent consent = privacyComplianceService.recordConsent(
            child,
            request.getParentEmail(),
            request.getConsentType(),
            request.getConsentGiven(),
            request.getConsentText(),
            ipAddress,
            userAgent
        );
        
        return ResponseEntity.ok(consent);
    }
    
    /**
     * Get all consents for a child
     */
    @GetMapping("/consent/child/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<List<ParentalConsent>> getChildConsents(@PathVariable Long childId) {
        
        ChildProfile child = userService.getChildProfile(childId);
        List<ParentalConsent> consents = privacyComplianceService.getChildConsents(child);
        
        return ResponseEntity.ok(consents);
    }
    
    /**
     * Check COPPA compliance status for a child
     */
    @GetMapping("/compliance/coppa/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<Boolean> checkCOPPACompliance(@PathVariable Long childId) {
        
        ChildProfile child = userService.getChildProfile(childId);
        boolean compliant = privacyComplianceService.isCOPPACompliant(child);
        
        return ResponseEntity.ok(compliant);
    }
    
    /**
     * Check FERPA compliance status for a child
     */
    @GetMapping("/compliance/ferpa/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<Boolean> checkFERPACompliance(@PathVariable Long childId) {
        
        ChildProfile child = userService.getChildProfile(childId);
        boolean compliant = privacyComplianceService.isFERPACompliant(child);
        
        return ResponseEntity.ok(compliant);
    }
    
    /**
     * Export anonymized data for sharing with teachers/therapists
     */
    @PostMapping("/export/anonymized")
    @PreAuthorize("hasAnyAuthority('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<DataExportResponse> exportAnonymizedData(@Valid @RequestBody DataExportRequest request) {
        
        logger.info("Anonymized data export requested for child {} by {}", request.getChildId(), request.getRequestedBy());
        
        DataExportResponse response = dataExportService.exportAnonymizedData(request);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Export complete data for parental access
     */
    @PostMapping("/export/parental")
    @PreAuthorize("hasAuthority('PARENT')")
    public ResponseEntity<DataExportResponse> exportParentalData(@Valid @RequestBody DataExportRequest request) {
        
        logger.info("Parental data export requested for child {} by {}", request.getChildId(), request.getRequestedBy());
        
        DataExportResponse response = dataExportService.exportParentalData(request);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Revoke all consents for a child (for account deletion)
     */
    @PostMapping("/consent/revoke-all/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ADMIN')")
    public ResponseEntity<Void> revokeAllConsents(@PathVariable Long childId) {
        
        logger.info("Revoking all consents for child {}", childId);
        
        ChildProfile child = userService.getChildProfile(childId);
        privacyComplianceService.revokeAllConsents(child);
        
        return ResponseEntity.ok().build();
    }
    
    /**
     * Get data purging statistics (admin only)
     */
    @GetMapping("/admin/purging-stats")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<DataPurgingService.DataPurgingStats> getDataPurgingStats() {
        
        DataPurgingService.DataPurgingStats stats = dataPurgingService.getDataPurgingStats();
        
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Manually trigger data purging for a specific data type (admin only)
     */
    @PostMapping("/admin/purge/{dataType}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> purgeDataByType(@PathVariable String dataType) {
        
        logger.info("Manual data purging requested for type: {}", dataType);
        
        dataPurgingService.purgeDataByType(dataType);
        
        return ResponseEntity.ok().build();
    }
    
    /**
     * Initialize default data retention policies (admin only)
     */
    @PostMapping("/admin/init-retention-policies")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> initializeRetentionPolicies() {
        
        logger.info("Initializing default data retention policies");
        
        privacyComplianceService.initializeDefaultRetentionPolicies();
        
        return ResponseEntity.ok().build();
    }
    
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}