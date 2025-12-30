package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.DataRetentionPolicy;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import com.adaptivelearning.users.repository.DataRetentionPolicyRepository;
import com.adaptivelearning.users.repository.ParentalConsentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for managing privacy compliance including COPPA and FERPA requirements
 */
@Service
@Transactional
public class PrivacyComplianceService {
    
    private static final Logger logger = LoggerFactory.getLogger(PrivacyComplianceService.class);
    
    @Autowired
    private ParentalConsentRepository consentRepository;
    
    @Autowired
    private DataRetentionPolicyRepository retentionPolicyRepository;
    
    @Autowired
    private UserService userService;
    
    /**
     * Records parental consent for a specific child and consent type
     */
    public ParentalConsent recordConsent(ChildProfile child, String parentEmail, ConsentType consentType, 
                                       Boolean consentGiven, String consentText, String ipAddress, String userAgent) {
        
        // Check if consent already exists and revoke previous consent if needed
        Optional<ParentalConsent> existingConsent = consentRepository
            .findByChildAndConsentTypeAndRevokedFalse(child, consentType);
        
        if (existingConsent.isPresent()) {
            existingConsent.get().revoke();
            consentRepository.save(existingConsent.get());
            logger.info("Revoked previous consent for child {} and type {}", child.getId(), consentType);
        }
        
        // Create new consent record
        ParentalConsent consent = new ParentalConsent(child, parentEmail, consentType, consentGiven);
        consent.setConsentText(consentText);
        consent.setIpAddress(ipAddress);
        consent.setUserAgent(userAgent);
        
        // Set expiry date based on consent type (COPPA requires renewal)
        if (consentType == ConsentType.PLATFORM_USAGE || consentType == ConsentType.BEHAVIORAL_DATA) {
            consent.setExpiryDate(LocalDateTime.now().plusYears(1)); // Annual renewal for critical consents
        }
        
        ParentalConsent savedConsent = consentRepository.save(consent);
        logger.info("Recorded {} consent for child {}: {}", consentType, child.getId(), consentGiven);
        
        return savedConsent;
    }
    
    /**
     * Checks if valid consent exists for a child and specific consent type
     */
    public boolean hasValidConsent(ChildProfile child, ConsentType consentType) {
        Optional<ParentalConsent> consent = consentRepository
            .findByChildAndConsentTypeAndRevokedFalse(child, consentType);
        
        return consent.isPresent() && consent.get().isValid();
    }
    
    /**
     * Checks if all required consents are present for COPPA compliance
     */
    public boolean isCOPPACompliant(ChildProfile child) {
        // Children under 13 require parental consent under COPPA
        if (child.getAge() >= 13) {
            return true;
        }
        
        // Check required consents for children under 13
        return hasValidConsent(child, ConsentType.PLATFORM_USAGE) &&
               hasValidConsent(child, ConsentType.BEHAVIORAL_DATA);
    }
    
    /**
     * Checks if FERPA compliance requirements are met
     */
    public boolean isFERPACompliant(ChildProfile child) {
        // FERPA applies to educational records
        // If child has teacher email, educational sharing consent is required
        if (child.getTeacherEmail() != null && !child.getTeacherEmail().isEmpty()) {
            return hasValidConsent(child, ConsentType.EDUCATIONAL_SHARING);
        }
        
        return true;
    }
    
    /**
     * Revokes all consents for a child (for account deletion)
     */
    public void revokeAllConsents(ChildProfile child) {
        List<ParentalConsent> consents = consentRepository.findByChildAndRevokedFalse(child);
        
        for (ParentalConsent consent : consents) {
            consent.revoke();
            consentRepository.save(consent);
        }
        
        logger.info("Revoked all consents for child {}", child.getId());
    }
    
    /**
     * Gets all consents for a child
     */
    public List<ParentalConsent> getChildConsents(ChildProfile child) {
        return consentRepository.findByChildOrderByCreatedAtDesc(child);
    }
    
    /**
     * Scheduled task to check for expired consents and notify parents
     * Runs daily at 2 AM
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void checkExpiredConsents() {
        logger.info("Starting expired consent check");
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime warningThreshold = now.plusDays(30); // Warn 30 days before expiry
        
        List<ParentalConsent> expiringConsents = consentRepository
            .findByExpiryDateBetweenAndRevokedFalse(now, warningThreshold);
        
        for (ParentalConsent consent : expiringConsents) {
            logger.warn("Consent {} for child {} expires on {}", 
                consent.getConsentType(), consent.getChild().getId(), consent.getExpiryDate());
            
            // In a real implementation, send notification email to parent
            // notificationService.sendConsentExpiryWarning(consent);
        }
        
        // Find and handle expired consents
        List<ParentalConsent> expiredConsents = consentRepository
            .findByExpiryDateBeforeAndRevokedFalse(now);
        
        for (ParentalConsent consent : expiredConsents) {
            logger.warn("Consent {} for child {} has expired", 
                consent.getConsentType(), consent.getChild().getId());
            
            // Automatically revoke expired consents
            consent.revoke();
            consentRepository.save(consent);
            
            // In a real implementation, notify parent and potentially suspend account
            // notificationService.sendConsentExpiredNotification(consent);
        }
        
        logger.info("Completed expired consent check. Found {} expiring, {} expired", 
            expiringConsents.size(), expiredConsents.size());
    }
    
    /**
     * Validates that a child profile meets all privacy compliance requirements
     */
    public void validatePrivacyCompliance(ChildProfile child) {
        if (!isCOPPACompliant(child)) {
            throw new IllegalStateException("Child profile does not meet COPPA compliance requirements");
        }
        
        if (!isFERPACompliant(child)) {
            throw new IllegalStateException("Child profile does not meet FERPA compliance requirements");
        }
    }
    
    /**
     * Creates default data retention policies if they don't exist
     */
    public void initializeDefaultRetentionPolicies() {
        createRetentionPolicyIfNotExists("CHILD_PROFILE", 2555, // 7 years (FERPA requirement)
            "Child profile data including name, age, and basic information");
        
        createRetentionPolicyIfNotExists("BEHAVIORAL_DATA", 1095, // 3 years
            "Behavioral interaction data and learning patterns");
        
        createRetentionPolicyIfNotExists("LEARNING_SESSION", 1095, // 3 years
            "Learning session records and progress data");
        
        createRetentionPolicyIfNotExists("SENSORY_PROFILE", 2555, // 7 years
            "Sensory preferences and accessibility settings");
        
        createRetentionPolicyIfNotExists("PARENTAL_CONSENT", 2555, // 7 years
            "Parental consent records for compliance");
    }
    
    private void createRetentionPolicyIfNotExists(String dataType, Integer days, String description) {
        if (!retentionPolicyRepository.existsByDataType(dataType)) {
            DataRetentionPolicy policy = new DataRetentionPolicy(dataType, days, description);
            retentionPolicyRepository.save(policy);
            logger.info("Created retention policy for {}: {} days", dataType, days);
        }
    }
}