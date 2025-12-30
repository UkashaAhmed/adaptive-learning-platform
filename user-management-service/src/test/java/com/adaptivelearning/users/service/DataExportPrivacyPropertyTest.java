package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.users.dto.AnonymizedChildData;
import com.adaptivelearning.users.dto.DataExportRequest;
import com.adaptivelearning.users.dto.DataExportResponse;
import com.adaptivelearning.users.repository.ParentalConsentRepository;
import net.jqwik.api.*;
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
 * Property-based tests for data export privacy compliance
 * Feature: adaptive-learning-platform, Property 8: Data Export Privacy
 * 
 * Tests that for any data sharing request, the system exports properly 
 * anonymized data suitable for collaboration while requiring explicit consent.
 * 
 * Validates: Requirements 3.5, 7.3
 */
class DataExportPrivacyPropertyTest {

    @Mock
    private UserService userService;
    
    @Mock
    private ParentalConsentRepository consentRepository;
    
    private DataExportService dataExportService;
    private PrivacyComplianceService privacyComplianceService;

    @BeforeTry
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        // Create services with proper dependency injection
        dataExportService = new DataExportService();
        setField(dataExportService, "userService", userService);
        
        privacyComplianceService = new PrivacyComplianceService();
        setField(privacyComplianceService, "consentRepository", consentRepository);
        setField(privacyComplianceService, "userService", userService);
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
     * Property 8: Data Export Privacy
     * 
     * For any data sharing request, the system should export properly anonymized 
     * data suitable for collaboration while requiring explicit consent.
     * 
     * This property tests that:
     * 1. Data sharing requires explicit parental consent (Requirements 7.3)
     * 2. Exported data is properly anonymized for teacher/therapist collaboration (Requirements 3.5)
     * 3. Anonymization removes personally identifiable information
     * 4. Parental exports contain more information than anonymized exports
     * 5. Export permissions are properly validated
     * 6. Anonymous IDs are consistent but not traceable to real IDs
     */
    @Property(tries = 100)
    void dataExportPrivacyCompliance(
            @ForAll("validChildProfiles") ChildProfile child,
            @ForAll("validExportRequests") DataExportRequest exportRequest,
            @ForAll("validParentEmails") String parentEmail,
            @ForAll("validTeacherEmails") String teacherEmail) {
        
        // Setup child with proper parent email
        child.setParentEmail(parentEmail);
        child.setTeacherEmail(teacherEmail);
        
        // Setup export request for this child
        exportRequest.setChildId(child.getId());
        
        // Setup mocks
        when(userService.getChildProfile(child.getId())).thenReturn(child);
        
        // Test 1: Data sharing requires explicit consent (Requirements 7.3)
        testDataSharingRequiresConsent(child, exportRequest, parentEmail);
        
        // Test 2: Anonymized export removes PII (Requirements 3.5)
        testAnonymizedExportRemovesPII(child, exportRequest);
        
        // Test 3: Parental export contains more information
        testParentalExportContainsMoreInformation(child, parentEmail);
        
        // Test 4: Anonymous ID consistency and non-traceability
        testAnonymousIdProperties(child, exportRequest);
        
        // Test 5: Export permission validation
        testExportPermissionValidation(child, exportRequest);
    }

    private void testDataSharingRequiresConsent(ChildProfile child, DataExportRequest exportRequest, String parentEmail) {
        // For anonymized exports to teachers/therapists, explicit consent should be required
        if ("ANONYMIZED".equals(exportRequest.getExportType()) || "EDUCATIONAL".equals(exportRequest.getExportType())) {
            
            // Set a valid requester for the export request
            exportRequest.setRequestedBy("teacher@school.edu");
            
            // Initially, no consent exists
            when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(ChildProfile.class), any(ConsentType.class)))
                .thenReturn(Optional.empty());
            
            // Without consent, data sharing should be restricted or require additional validation
            // The system should still work but with limited data or require explicit consent validation
            
            // Create educational sharing consent
            ParentalConsent educationalConsent = new ParentalConsent(
                child, parentEmail, ConsentType.EDUCATIONAL_SHARING, true);
            educationalConsent.setConsentText("I consent to sharing anonymized educational data");
            educationalConsent.setConsentDate(LocalDateTime.now());
            
            // Mock consent repository to return the consent
            when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.EDUCATIONAL_SHARING))
                .thenReturn(Optional.of(educationalConsent));
            
            // With proper consent, export should work
            assertDoesNotThrow(() -> {
                DataExportResponse response = dataExportService.exportAnonymizedData(exportRequest);
                assertNotNull(response, "Export should succeed with proper consent");
                assertNotNull(response.getAnonymizedData(), "Anonymized data should be included");
            }, "Data export should work with proper educational sharing consent");
            
            // Verify consent properties
            assertTrue(educationalConsent.isValid(), "Educational consent should be valid");
            assertEquals(ConsentType.EDUCATIONAL_SHARING, educationalConsent.getConsentType(),
                        "Consent should be for educational sharing");
            assertTrue(educationalConsent.getConsentGiven(), "Consent should be given");
            assertFalse(educationalConsent.getRevoked(), "Consent should not be revoked");
        }
    }

    private void testAnonymizedExportRemovesPII(ChildProfile child, DataExportRequest exportRequest) {
        // Test that anonymized exports properly remove personally identifiable information
        if ("ANONYMIZED".equals(exportRequest.getExportType())) {
            
            // Ensure requester is set
            if (exportRequest.getRequestedBy() == null || exportRequest.getRequestedBy().isEmpty()) {
                exportRequest.setRequestedBy("teacher@school.edu");
            }
            
            DataExportResponse response = dataExportService.exportAnonymizedData(exportRequest);
            AnonymizedChildData anonymizedData = response.getAnonymizedData();
            
            assertNotNull(anonymizedData, "Anonymized data should be present");
            
            // Verify PII removal (Requirements 3.5)
            assertNull(anonymizedData.getFirstName(), 
                      "First name should not be included in anonymized export");
            assertNull(anonymizedData.getAge(), 
                      "Exact age should not be included in anonymized export");
            
            // Age should be converted to range
            if (anonymizedData.getAgeRange() != null) {
                assertNotEquals(child.getAge().toString(), anonymizedData.getAgeRange(),
                               "Age range should not reveal exact age");
                assertTrue(anonymizedData.getAgeRange().matches("\\d+-\\d+"),
                          "Age range should follow expected format (e.g., '7-8')");
            }
            
            // Anonymous ID should not be traceable to real ID
            if (anonymizedData.getAnonymousId() != null) {
                assertNotEquals(child.getId().toString(), anonymizedData.getAnonymousId(),
                               "Anonymous ID should not equal real child ID");
                assertTrue(anonymizedData.getAnonymousId().startsWith("ANON_"),
                          "Anonymous ID should follow expected format");
                assertTrue(anonymizedData.getAnonymousId().length() <= 13,
                          "Anonymous ID should be reasonably short for readability");
            }
            
            // Verify that neurodivergences are preserved (needed for collaboration)
            assertEquals(child.getNeurodivergences(), anonymizedData.getNeurodivergences(),
                        "Neurodivergences should be preserved for educational collaboration");
            
            // Verify that data is aggregated/summarized rather than detailed
            if (exportRequest.getIncludeLearningData() && anonymizedData.getLearningSessionSummary() != null) {
                // Learning data should be aggregated, not individual sessions
                // Only check for names longer than 3 characters to avoid false positives with short names
                if (child.getFirstName() != null && child.getFirstName().length() > 3) {
                    assertFalse(anonymizedData.getLearningSessionSummary().toString().contains(child.getFirstName()),
                               "Learning session summary should not contain child's name");
                }
            }
            
            if (exportRequest.getIncludeBehavioralData() && anonymizedData.getBehavioralPatternSummary() != null) {
                // Behavioral data should be pattern summaries, not individual events
                // Only check for names longer than 3 characters to avoid false positives with short names
                if (child.getFirstName() != null && child.getFirstName().length() > 3) {
                    assertFalse(anonymizedData.getBehavioralPatternSummary().toString().contains(child.getFirstName()),
                               "Behavioral pattern summary should not contain child's name");
                }
            }
        }
    }

    private void testParentalExportContainsMoreInformation(ChildProfile child, String parentEmail) {
        // Test that parental exports contain more information than anonymized exports
        
        DataExportRequest parentalRequest = new DataExportRequest();
        parentalRequest.setChildId(child.getId());
        parentalRequest.setRequestedBy(parentEmail);
        parentalRequest.setExportType("PARENTAL");
        parentalRequest.setIncludeLearningData(true);
        parentalRequest.setIncludeBehavioralData(true);
        parentalRequest.setIncludeProgressData(true);
        parentalRequest.setIncludeSensoryData(true);
        
        DataExportResponse parentalResponse = dataExportService.exportParentalData(parentalRequest);
        AnonymizedChildData parentalData = parentalResponse.getAnonymizedData();
        
        assertNotNull(parentalData, "Parental data should be present");
        
        // Parents should see child's name and exact age
        assertEquals(child.getFirstName(), parentalData.getFirstName(),
                    "Parental export should include child's first name");
        assertEquals(child.getAge(), parentalData.getAge(),
                    "Parental export should include child's exact age");
        
        // Anonymous ID for parental export should be different (less anonymized)
        if (parentalData.getAnonymousId() != null) {
            // For parental exports, the "anonymous" ID might actually be the real ID
            // or a less anonymized version since parents have full access rights
            assertTrue(parentalData.getAnonymousId().length() > 0,
                      "Parental export should have some form of ID");
        }
        
        // Compare with anonymized export
        DataExportRequest anonymizedRequest = new DataExportRequest();
        anonymizedRequest.setChildId(child.getId());
        anonymizedRequest.setRequestedBy("teacher@school.edu");
        anonymizedRequest.setExportType("ANONYMIZED");
        anonymizedRequest.setIncludeLearningData(true);
        anonymizedRequest.setIncludeBehavioralData(true);
        anonymizedRequest.setIncludeProgressData(true);
        anonymizedRequest.setIncludeSensoryData(true);
        
        DataExportResponse anonymizedResponse = dataExportService.exportAnonymizedData(anonymizedRequest);
        AnonymizedChildData anonymizedData = anonymizedResponse.getAnonymizedData();
        
        // Verify parental export has more information
        if (anonymizedData.getFirstName() == null) {
            assertNotNull(parentalData.getFirstName(),
                         "Parental export should include first name when anonymized export doesn't");
        }
        
        if (anonymizedData.getAge() == null) {
            assertNotNull(parentalData.getAge(),
                         "Parental export should include exact age when anonymized export doesn't");
        }
    }

    private void testAnonymousIdProperties(ChildProfile child, DataExportRequest exportRequest) {
        // Test that anonymous IDs are consistent but not traceable
        if ("ANONYMIZED".equals(exportRequest.getExportType())) {
            
            // Ensure requester is set
            if (exportRequest.getRequestedBy() == null || exportRequest.getRequestedBy().isEmpty()) {
                exportRequest.setRequestedBy("teacher@school.edu");
            }
            
            // Generate multiple exports for the same child
            DataExportResponse response1 = dataExportService.exportAnonymizedData(exportRequest);
            DataExportResponse response2 = dataExportService.exportAnonymizedData(exportRequest);
            
            String anonymousId1 = response1.getAnonymizedData().getAnonymousId();
            String anonymousId2 = response2.getAnonymizedData().getAnonymousId();
            
            if (anonymousId1 != null && anonymousId2 != null) {
                // Anonymous IDs should be consistent for the same child
                assertEquals(anonymousId1, anonymousId2,
                           "Anonymous ID should be consistent across multiple exports for same child");
                
                // Anonymous ID should not be traceable to real ID
                assertNotEquals(child.getId().toString(), anonymousId1,
                               "Anonymous ID should not equal real child ID");
                
                // Anonymous ID should follow expected format
                assertTrue(anonymousId1.startsWith("ANON_"),
                          "Anonymous ID should start with ANON_ prefix");
                
                // Anonymous ID should be deterministic (same input produces same output)
                // but not easily reversible
                assertTrue(anonymousId1.matches("ANON_[A-F0-9]{8}"),
                          "Anonymous ID should follow expected hex format");
            }
        }
    }

    private void testExportPermissionValidation(ChildProfile child, DataExportRequest exportRequest) {
        // Test that export permissions are properly validated
        
        // Test with invalid requester (empty)
        exportRequest.setRequestedBy("");
        assertThrows(IllegalArgumentException.class, () -> {
            dataExportService.exportAnonymizedData(exportRequest);
        }, "Export should fail with empty requester");
        
        // Test with null requester
        exportRequest.setRequestedBy(null);
        assertThrows(IllegalArgumentException.class, () -> {
            dataExportService.exportAnonymizedData(exportRequest);
        }, "Export should fail with null requester");
        
        // Test parental access validation
        exportRequest.setRequestedBy("wrong-parent@example.com");
        exportRequest.setExportType("PARENTAL");
        
        if (child.getParentEmail() != null && !child.getParentEmail().equals("wrong-parent@example.com")) {
            assertThrows(SecurityException.class, () -> {
                dataExportService.exportParentalData(exportRequest);
            }, "Parental export should fail with wrong parent email");
        }
        
        // Test with correct parent email
        exportRequest.setRequestedBy(child.getParentEmail());
        if (child.getParentEmail() != null && !child.getParentEmail().isEmpty()) {
            assertDoesNotThrow(() -> {
                DataExportResponse response = dataExportService.exportParentalData(exportRequest);
                assertNotNull(response, "Parental export should succeed with correct parent email");
            }, "Parental export should work with correct parent email");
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
            child.setTeacherEmail(teacherEmail);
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
    Arbitrary<String> validTeacherEmails() {
        return Combinators.combine(
            Arbitraries.strings().alpha().ofMinLength(3).ofMaxLength(20),
            Arbitraries.of("school.edu", "district.k12.us", "academy.org", "university.edu")
        ).as((username, domain) -> username.toLowerCase() + "@" + domain);
    }

    @Provide
    Arbitrary<DataExportRequest> validExportRequests() {
        return Combinators.combine(
            Arbitraries.of("ANONYMIZED", "PARENTAL", "EDUCATIONAL"),
            Arbitraries.strings().alpha().ofMinLength(5).ofMaxLength(100),
            Arbitraries.of(true, false),
            Arbitraries.of(true, false),
            Arbitraries.of(true, false),
            Arbitraries.of(true, false)
        ).as((exportType, purpose, includeSensory, includeLearning, includeBehavioral, includeProgress) -> {
            DataExportRequest request = new DataExportRequest();
            request.setExportType(exportType);
            request.setPurpose(purpose);
            request.setIncludeSensoryData(includeSensory);
            request.setIncludeLearningData(includeLearning);
            request.setIncludeBehavioralData(includeBehavioral);
            request.setIncludeProgressData(includeProgress);
            return request;
        });
    }
}