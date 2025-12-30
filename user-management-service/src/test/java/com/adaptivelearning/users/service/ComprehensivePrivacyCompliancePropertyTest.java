package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.DataRetentionPolicy;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.security.EncryptionService;
import com.adaptivelearning.users.dto.DataExportRequest;
import com.adaptivelearning.users.dto.DataExportResponse;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.DataRetentionPolicyRepository;
import com.adaptivelearning.users.repository.ParentalConsentRepository;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.StringLength;
import net.jqwik.api.lifecycle.BeforeTry;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Property-based tests for comprehensive privacy compliance
 * Feature: adaptive-learning-platform, Property 17: Comprehensive Privacy Compliance
 * 
 * Tests that for any data collection, processing, retention, or regulatory requirement, 
 * the system maintains encryption, privacy-compliant processing, automatic purging, 
 * and standards compliance (COPPA, FERPA).
 * 
 * Validates: Requirements 7.2, 7.4, 7.5
 */
class ComprehensivePrivacyCompliancePropertyTest {

    @Mock
    private ParentalConsentRepository consentRepository;
    
    @Mock
    private DataRetentionPolicyRepository retentionPolicyRepository;
    
    @Mock
    private ChildProfileRepository childProfileRepository;
    
    @Mock
    private UserService userService;
    
    private PrivacyComplianceService privacyComplianceService;
    private DataPurgingService dataPurgingService;
    private DataExportService dataExportService;
    private EncryptionService encryptionService;

    @BeforeTry
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Create services with proper dependency injection
        privacyComplianceService = new PrivacyComplianceService();
        // Use reflection to set private fields
        setField(privacyComplianceService, "consentRepository", consentRepository);
        setField(privacyComplianceService, "retentionPolicyRepository", retentionPolicyRepository);
        setField(privacyComplianceService, "userService", userService);
        
        dataPurgingService = new DataPurgingService();
        setField(dataPurgingService, "retentionPolicyRepository", retentionPolicyRepository);
        setField(dataPurgingService, "childProfileRepository", childProfileRepository);
        setField(dataPurgingService, "userService", userService);
        
        dataExportService = new DataExportService();
        setField(dataExportService, "userService", userService);
        
        encryptionService = new EncryptionService();
        // Set a test encryption key (32 bytes for AES-256)
        setField(encryptionService, "encryptionKey", "dGVzdC1lbmNyeXB0aW9uLWtleS0xMjM0NTY3ODkwMTI=");
    }
    
    private void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field " + fieldName, e);
        }
    }

    /**
     * Property 17: Comprehensive Privacy Compliance
     * 
     * For any data collection, processing, retention, or regulatory requirement, 
     * the system should maintain encryption, privacy-compliant processing, 
     * automatic purging, and standards compliance (COPPA, FERPA).
     * 
     * This property tests that:
     * 1. Data encryption is properly applied to sensitive information (Requirements 7.2)
     * 2. COPPA compliance is enforced for children under 13 (Requirements 7.4)
     * 3. FERPA compliance is maintained for educational data sharing (Requirements 7.5)
     * 4. Data retention policies are properly enforced
     * 5. Parental consent is properly managed and validated
     * 6. Data export maintains privacy through anonymization
     * 7. Automatic data purging works according to retention policies
     */
    @Property(tries = 100)
    void comprehensivePrivacyCompliance(
            @ForAll("validChildProfiles") ChildProfile child,
            @ForAll("validParentEmails") String parentEmail,
            @ForAll("validConsentTypes") ConsentType consentType,
            @ForAll("validSensitiveData") String sensitiveData,
            @ForAll("validRetentionPolicies") DataRetentionPolicy retentionPolicy) {
        
        // Test 1: Data Encryption Compliance (Requirements 7.2)
        testDataEncryptionCompliance(sensitiveData);
        
        // Test 2: COPPA Compliance for children under 13 (Requirements 7.4)
        testCOPPACompliance(child, parentEmail, consentType);
        
        // Test 3: FERPA Compliance for educational data (Requirements 7.5)
        testFERPACompliance(child, parentEmail);
        
        // Test 4: Data Retention Policy Enforcement
        testDataRetentionPolicyEnforcement(retentionPolicy);
        
        // Test 5: Parental Consent Management
        testParentalConsentManagement(child, parentEmail, consentType);
        
        // Test 6: Privacy-Compliant Data Export
        testPrivacyCompliantDataExport(child, parentEmail);
        
        // Test 7: Automatic Data Purging
        testAutomaticDataPurging(child, retentionPolicy);
    }

    private void testDataEncryptionCompliance(String sensitiveData) {
        // Test that sensitive data is properly encrypted and decrypted
        if (sensitiveData != null && !sensitiveData.isEmpty()) {
            
            // Test encryption
            String encryptedData = encryptionService.encrypt(sensitiveData);
            
            // Verify encryption properties (Requirements 7.2)
            assertNotNull(encryptedData, "Encrypted data should not be null");
            assertNotEquals(sensitiveData, encryptedData, "Encrypted data should not equal original data");
            assertTrue(encryptedData.matches("^[A-Za-z0-9+/]*={0,2}$"),
                      "Encrypted data should be Base64 encoded");
            
            // Test decryption round-trip
            String decryptedData = encryptionService.decrypt(encryptedData);
            assertEquals(sensitiveData, decryptedData, "Decrypted data should match original");
            
            // Test that encryption is deterministic for same input (with different IVs)
            String encryptedData2 = encryptionService.encrypt(sensitiveData);
            assertNotEquals(encryptedData, encryptedData2,
                           "Each encryption should produce different ciphertext (due to random IV)");
            
            // But both should decrypt to same plaintext
            String decryptedData2 = encryptionService.decrypt(encryptedData2);
            assertEquals(sensitiveData, decryptedData2, "Both encryptions should decrypt to same plaintext");
        }
    }

    private void testCOPPACompliance(ChildProfile child, String parentEmail, ConsentType consentType) {
        // Setup mocks for COPPA compliance testing
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(ChildProfile.class), any(ConsentType.class)))
            .thenReturn(Optional.empty());
        when(consentRepository.save(any(ParentalConsent.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // Test COPPA compliance for children under 13 (Requirements 7.4)
        if (child.getAge() < 13) {
            // Initially, child should not be COPPA compliant without consent
            assertFalse(privacyComplianceService.isCOPPACompliant(child),
                       "Child under 13 should not be COPPA compliant without consent");
            
            // Record required consents for COPPA compliance
            ParentalConsent platformConsent = privacyComplianceService.recordConsent(
                child, parentEmail, ConsentType.PLATFORM_USAGE, true, 
                "I consent to platform usage", "127.0.0.1", "Test User Agent");
            
            ParentalConsent behavioralConsent = privacyComplianceService.recordConsent(
                child, parentEmail, ConsentType.BEHAVIORAL_DATA, true, 
                "I consent to behavioral data collection", "127.0.0.1", "Test User Agent");
            
            // Verify consent properties
            assertNotNull(platformConsent, "Platform consent should be recorded");
            assertNotNull(behavioralConsent, "Behavioral consent should be recorded");
            assertEquals(child, platformConsent.getChild(), "Platform consent should be for correct child");
            assertEquals(child, behavioralConsent.getChild(), "Behavioral consent should be for correct child");
            assertTrue(platformConsent.getConsentGiven(), "Platform consent should be given");
            assertTrue(behavioralConsent.getConsentGiven(), "Behavioral consent should be given");
            
            // Mock the consent repository to return the consents
            when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.PLATFORM_USAGE))
                .thenReturn(Optional.of(platformConsent));
            when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.BEHAVIORAL_DATA))
                .thenReturn(Optional.of(behavioralConsent));
            
            // Now child should be COPPA compliant
            assertTrue(privacyComplianceService.isCOPPACompliant(child),
                      "Child under 13 should be COPPA compliant with required consents");
            
        } else {
            // Children 13 and over don't require parental consent under COPPA
            assertTrue(privacyComplianceService.isCOPPACompliant(child),
                      "Child 13 or over should be COPPA compliant by default");
        }
    }

    private void testFERPACompliance(ChildProfile child, String parentEmail) {
        // Test FERPA compliance for educational data sharing (Requirements 7.5)
        
        // Setup mocks
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(ChildProfile.class), any(ConsentType.class)))
            .thenReturn(Optional.empty());
        
        // If child has teacher email, educational sharing consent is required
        if (child.getTeacherEmail() != null && !child.getTeacherEmail().isEmpty()) {
            // Initially should not be FERPA compliant without consent
            assertFalse(privacyComplianceService.isFERPACompliant(child),
                       "Child with teacher email should not be FERPA compliant without educational sharing consent");
            
            // Record educational sharing consent
            ParentalConsent educationalConsent = new ParentalConsent(
                child, parentEmail, ConsentType.EDUCATIONAL_SHARING, true);
            educationalConsent.setConsentText("I consent to educational data sharing");
            
            // Mock the consent repository to return the consent
            when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.EDUCATIONAL_SHARING))
                .thenReturn(Optional.of(educationalConsent));
            
            // Now should be FERPA compliant
            assertTrue(privacyComplianceService.isFERPACompliant(child),
                      "Child with teacher email should be FERPA compliant with educational sharing consent");
            
        } else {
            // Children without teacher email don't require educational sharing consent
            assertTrue(privacyComplianceService.isFERPACompliant(child),
                      "Child without teacher email should be FERPA compliant by default");
        }
    }

    private void testDataRetentionPolicyEnforcement(DataRetentionPolicy retentionPolicy) {
        // Test that data retention policies are properly enforced
        
        assertNotNull(retentionPolicy, "Retention policy should not be null");
        assertNotNull(retentionPolicy.getDataType(), "Data type should be specified");
        assertNotNull(retentionPolicy.getRetentionPeriodDays(), "Retention period should be specified");
        assertTrue(retentionPolicy.getRetentionPeriodDays() > 0, "Retention period should be positive");
        
        // Test expiry date calculation
        LocalDateTime creationDate = LocalDateTime.now().minusDays(100);
        LocalDateTime expiryDate = retentionPolicy.calculateExpiryDate(creationDate);
        
        assertEquals(creationDate.plusDays(retentionPolicy.getRetentionPeriodDays()), expiryDate,
                    "Expiry date should be creation date plus retention period");
        
        // Test purge decision logic
        LocalDateTime oldCreationDate = LocalDateTime.now().minusDays(retentionPolicy.getRetentionPeriodDays() + 1);
        LocalDateTime recentCreationDate = LocalDateTime.now().minusDays(retentionPolicy.getRetentionPeriodDays() - 1);
        
        assertTrue(retentionPolicy.shouldPurge(oldCreationDate), "Old data should be marked for purging");
        assertFalse(retentionPolicy.shouldPurge(recentCreationDate), "Recent data should not be marked for purging");
    }

    private void testParentalConsentManagement(ChildProfile child, String parentEmail, ConsentType consentType) {
        // Test comprehensive parental consent management
        
        // Setup mocks
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(ChildProfile.class), any(ConsentType.class)))
            .thenReturn(Optional.empty());
        when(consentRepository.save(any(ParentalConsent.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // Record consent
        ParentalConsent consent = privacyComplianceService.recordConsent(
            child, parentEmail, consentType, true, 
            "Test consent text", "127.0.0.1", "Test User Agent");
        
        // Verify consent properties
        assertNotNull(consent, "Consent should be recorded");
        assertEquals(child, consent.getChild(), "Consent should be for correct child");
        assertEquals(parentEmail, consent.getParentEmail(), "Consent should be for correct parent");
        assertEquals(consentType, consent.getConsentType(), "Consent should be for correct type");
        assertTrue(consent.getConsentGiven(), "Consent should be given");
        assertNotNull(consent.getConsentDate(), "Consent date should be set");
        assertFalse(consent.getRevoked(), "Consent should not be revoked initially");
        assertTrue(consent.isValid(), "Consent should be valid initially");
        
        // Test consent expiry for critical consent types
        if (consentType == ConsentType.PLATFORM_USAGE || consentType == ConsentType.BEHAVIORAL_DATA) {
            assertNotNull(consent.getExpiryDate(), "Critical consent types should have expiry date");
            assertEquals(consent.getConsentDate().plusYears(1).toLocalDate(), 
                        consent.getExpiryDate().toLocalDate(),
                        "Critical consent should expire in 1 year");
        }
        
        // Test consent revocation
        consent.revoke();
        assertTrue(consent.getRevoked(), "Consent should be revoked after revoke() call");
        assertNotNull(consent.getRevokedDate(), "Revoked date should be set");
        assertFalse(consent.isValid(), "Revoked consent should not be valid");
    }

    private void testPrivacyCompliantDataExport(ChildProfile child, String parentEmail) {
        // Test that data export maintains privacy through proper anonymization
        
        // Setup mocks
        when(userService.getChildProfile(anyLong())).thenReturn(child);
        
        // Create data export request
        DataExportRequest exportRequest = new DataExportRequest();
        exportRequest.setChildId(child.getId());
        exportRequest.setRequestedBy("teacher@school.edu");
        exportRequest.setExportType("ANONYMIZED");
        exportRequest.setIncludeSensoryData(true);
        exportRequest.setIncludeLearningData(true);
        exportRequest.setIncludeBehavioralData(true);
        exportRequest.setIncludeProgressData(true);
        
        // Test anonymized export
        DataExportResponse response = dataExportService.exportAnonymizedData(exportRequest);
        
        // Verify export properties
        assertNotNull(response, "Export response should not be null");
        assertNotNull(response.getExportId(), "Export ID should be generated");
        assertNotNull(response.getExportDate(), "Export date should be set");
        assertNotNull(response.getAnonymizedData(), "Anonymized data should be included");
        
        // Verify anonymization
        if (response.getAnonymizedData().getAnonymousId() != null) {
            assertNotEquals(child.getId().toString(), response.getAnonymizedData().getAnonymousId(),
                           "Anonymous ID should not equal real child ID");
            assertTrue(response.getAnonymizedData().getAnonymousId().startsWith("ANON_"),
                      "Anonymous ID should follow expected format");
        }
        
        // Verify that sensitive data is not exposed
        assertNull(response.getAnonymizedData().getFirstName(),
                  "First name should not be included in anonymized export");
        
        // Test parental export (less anonymization)
        DataExportRequest parentalRequest = new DataExportRequest();
        parentalRequest.setChildId(child.getId());
        parentalRequest.setRequestedBy(child.getParentEmail());
        parentalRequest.setExportType("PARENTAL");
        
        DataExportResponse parentalResponse = dataExportService.exportParentalData(parentalRequest);
        
        // Verify parental export includes more information
        assertNotNull(parentalResponse, "Parental export should not be null");
        assertNotNull(parentalResponse.getAnonymizedData(), "Parental export should include anonymized data");
        
        // Parents should see child's name
        assertEquals(child.getFirstName(), parentalResponse.getAnonymizedData().getFirstName(),
                    "Parental export should include child's first name");
    }

    private void testAutomaticDataPurging(ChildProfile child, DataRetentionPolicy retentionPolicy) {
        // Test that automatic data purging works according to retention policies
        
        // Setup mocks
        when(retentionPolicyRepository.findByDataType(anyString()))
            .thenReturn(Optional.of(retentionPolicy));
        when(childProfileRepository.findAll()).thenReturn(Arrays.asList(child));
        when(childProfileRepository.save(any(ChildProfile.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // Test data purging statistics calculation
        DataPurgingService.DataPurgingStats stats = dataPurgingService.getDataPurgingStats();
        
        assertNotNull(stats, "Purging stats should not be null");
        assertTrue(stats.getBehavioralEventsToDelete() >= 0,
                  "Behavioral events to delete should be non-negative");
        assertTrue(stats.getLearningSessionsToDelete() >= 0,
                  "Learning sessions to delete should be non-negative");
        assertTrue(stats.getChildProfilesToDelete() >= 0,
                  "Child profiles to delete should be non-negative");
        
        // Test manual purging by data type
        assertDoesNotThrow(() -> dataPurgingService.purgeDataByType(retentionPolicy.getDataType()),
                          "Manual purging should not throw exceptions");
        
        // Verify that purging respects retention policies
        if (retentionPolicy.getDataType().equals("BEHAVIORAL_DATA")) {
            assertDoesNotThrow(() -> dataPurgingService.purgeExpiredBehavioralData(),
                              "Behavioral data purging should not throw exceptions");
        }
        
        if (retentionPolicy.getDataType().equals("LEARNING_SESSION")) {
            assertDoesNotThrow(() -> dataPurgingService.purgeExpiredLearningSessionData(),
                              "Learning session purging should not throw exceptions");
        }
        
        if (retentionPolicy.getDataType().equals("CHILD_PROFILE")) {
            assertDoesNotThrow(() -> dataPurgingService.purgeExpiredChildProfiles(),
                              "Child profile purging should not throw exceptions");
        }
    }

    // Generators for property-based testing

    @Provide
    Arbitrary<ChildProfile> validChildProfiles() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(50),
            Arbitraries.integers().between(5, 14),
            validNeurodivergenceSet(),
            validParentEmails(),
            validTeacherEmails()
        ).as((firstName, age, neurodivergences, parentEmail, teacherEmail) -> {
            ChildProfile child = new ChildProfile();
            child.setId((long) Math.abs(firstName.hashCode() % 1000) + 1);
            child.setFirstName(firstName);
            child.setAge(age);
            child.setNeurodivergences(neurodivergences);
            child.setParentEmail(parentEmail);
            child.setTeacherEmail(teacherEmail.orElse(null));
            child.setActive(true);
            child.setCreatedAt(LocalDateTime.now().minusDays(30));
            child.setUpdatedAt(LocalDateTime.now().minusDays(1));
            
            // Initialize collections to avoid NullPointerException
            child.setBehavioralEvents(new ArrayList<>());
            child.setLearningSessions(new ArrayList<>());
            
            return child;
        });
    }

    @Provide
    Arbitrary<Set<Neurodivergence>> validNeurodivergenceSet() {
        return Arbitraries.of(Neurodivergence.class)
            .set()
            .ofMinSize(1)
            .ofMaxSize(3);
    }

    @Provide
    Arbitrary<String> validParentEmails() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
            Arbitraries.of("gmail.com", "yahoo.com", "hotmail.com", "example.com")
        ).as((username, domain) -> username.toLowerCase() + "@" + domain);
    }

    @Provide
    Arbitrary<Optional<String>> validTeacherEmails() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
            Arbitraries.of("school.edu", "district.k12.us", "academy.org", "university.edu")
        ).as((username, domain) -> username.toLowerCase() + "@" + domain)
         .optional();
    }

    @Provide
    Arbitrary<ConsentType> validConsentTypes() {
        return Arbitraries.of(ConsentType.class);
    }

    @Provide
    Arbitrary<String> validSensitiveData() {
        return Arbitraries.oneOf(
            Arbitraries.strings().alpha().ofMinLength(1).ofMaxLength(100),
            Arbitraries.strings().numeric().ofMinLength(5).ofMaxLength(20),
            Arbitraries.strings().withCharRange('a', 'z').withCharRange('A', 'Z')
                      .withCharRange('0', '9').withChars(' ', '.', ',')
                      .ofMinLength(10).ofMaxLength(200)
        );
    }

    @Provide
    Arbitrary<DataRetentionPolicy> validRetentionPolicies() {
        return Combinators.combine(
            Arbitraries.of("CHILD_PROFILE", "BEHAVIORAL_DATA", "LEARNING_SESSION", "SENSORY_PROFILE", "PARENTAL_CONSENT"),
            Arbitraries.integers().between(30, 2555), // 30 days to 7 years
            Arbitraries.strings().alpha().ofMinLength(10).ofMaxLength(200)
        ).as((dataType, retentionDays, description) -> {
            DataRetentionPolicy policy = new DataRetentionPolicy(dataType, retentionDays, description);
            policy.setId((long) Math.abs(dataType.hashCode() % 1000) + 1);
            policy.setActive(true);
            policy.setLegalBasis("COPPA/FERPA compliance requirements");
            return policy;
        });
    }
}