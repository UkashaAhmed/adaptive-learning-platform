package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.DataRetentionPolicy;
import com.adaptivelearning.models.entity.ParentalConsent;
import com.adaptivelearning.models.enums.ConsentType;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.users.repository.DataRetentionPolicyRepository;
import com.adaptivelearning.users.repository.ParentalConsentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PrivacyComplianceService consent management workflows
 * Tests Requirements: 7.2, 7.3, 7.4, 7.5
 */
@ExtendWith(MockitoExtension.class)
class PrivacyComplianceServiceTest {
    
    @Mock
    private ParentalConsentRepository consentRepository;
    
    @Mock
    private DataRetentionPolicyRepository retentionPolicyRepository;
    
    @Mock
    private UserService userService;
    
    private PrivacyComplianceService privacyComplianceService;
    
    @BeforeEach
    void setUp() {
        privacyComplianceService = new PrivacyComplianceService();
        ReflectionTestUtils.setField(privacyComplianceService, "consentRepository", consentRepository);
        ReflectionTestUtils.setField(privacyComplianceService, "retentionPolicyRepository", retentionPolicyRepository);
        ReflectionTestUtils.setField(privacyComplianceService, "userService", userService);
    }
    
    @Test
    @DisplayName("Should record new parental consent successfully")
    void testRecordNewConsent() {
        // Given
        ChildProfile child = createTestChild(8);
        String parentEmail = "parent@example.com";
        ConsentType consentType = ConsentType.PLATFORM_USAGE;
        String consentText = "I consent to platform usage";
        String ipAddress = "192.168.1.1";
        String userAgent = "Mozilla/5.0";
        
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, consentType))
            .thenReturn(Optional.empty());
        when(consentRepository.save(any(ParentalConsent.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        ParentalConsent result = privacyComplianceService.recordConsent(
            child, parentEmail, consentType, true, consentText, ipAddress, userAgent);
        
        // Then
        assertNotNull(result, "Consent should be recorded");
        assertEquals(child, result.getChild());
        assertEquals(parentEmail, result.getParentEmail());
        assertEquals(consentType, result.getConsentType());
        assertTrue(result.getConsentGiven());
        assertEquals(consentText, result.getConsentText());
        assertEquals(ipAddress, result.getIpAddress());
        assertEquals(userAgent, result.getUserAgent());
        assertNotNull(result.getExpiryDate(), "Expiry date should be set for platform usage consent");
        
        verify(consentRepository).save(any(ParentalConsent.class));
    }
    
    @Test
    @DisplayName("Should revoke existing consent when recording new consent")
    void testRevokeExistingConsentWhenRecordingNew() {
        // Given
        ChildProfile child = createTestChild(8);
        ConsentType consentType = ConsentType.PLATFORM_USAGE;
        
        ParentalConsent existingConsent = new ParentalConsent(child, "parent@example.com", consentType, true);
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, consentType))
            .thenReturn(Optional.of(existingConsent));
        when(consentRepository.save(any(ParentalConsent.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        privacyComplianceService.recordConsent(
            child, "parent@example.com", consentType, false, "Withdrawing consent", "192.168.1.1", "Mozilla/5.0");
        
        // Then
        assertTrue(existingConsent.getRevoked(), "Existing consent should be revoked");
        assertNotNull(existingConsent.getRevokedDate(), "Revoked date should be set");
        verify(consentRepository, times(2)).save(any(ParentalConsent.class)); // Once for revoke, once for new
    }
    
    @Test
    @DisplayName("Should check valid consent correctly")
    void testHasValidConsent() {
        // Given
        ChildProfile child = createTestChild(8);
        ConsentType consentType = ConsentType.BEHAVIORAL_DATA;
        
        ParentalConsent validConsent = new ParentalConsent(child, "parent@example.com", consentType, true);
        validConsent.setExpiryDate(LocalDateTime.now().plusMonths(6)); // Valid for 6 more months
        
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, consentType))
            .thenReturn(Optional.of(validConsent));
        
        // When
        boolean hasValidConsent = privacyComplianceService.hasValidConsent(child, consentType);
        
        // Then
        assertTrue(hasValidConsent, "Should have valid consent");
    }
    
    @Test
    @DisplayName("Should detect expired consent")
    void testExpiredConsent() {
        // Given
        ChildProfile child = createTestChild(8);
        ConsentType consentType = ConsentType.BEHAVIORAL_DATA;
        
        ParentalConsent expiredConsent = new ParentalConsent(child, "parent@example.com", consentType, true);
        expiredConsent.setExpiryDate(LocalDateTime.now().minusDays(1)); // Expired yesterday
        
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, consentType))
            .thenReturn(Optional.of(expiredConsent));
        
        // When
        boolean hasValidConsent = privacyComplianceService.hasValidConsent(child, consentType);
        
        // Then
        assertFalse(hasValidConsent, "Should not have valid consent when expired");
    }
    
    @Test
    @DisplayName("Should check COPPA compliance for children under 13")
    void testCOPPAComplianceUnder13() {
        // Given
        ChildProfile child = createTestChild(10); // Under 13
        
        // Mock valid consents for required types
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.PLATFORM_USAGE))
            .thenReturn(Optional.of(createValidConsent(child, ConsentType.PLATFORM_USAGE)));
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.BEHAVIORAL_DATA))
            .thenReturn(Optional.of(createValidConsent(child, ConsentType.BEHAVIORAL_DATA)));
        
        // When
        boolean isCOPPACompliant = privacyComplianceService.isCOPPACompliant(child);
        
        // Then
        assertTrue(isCOPPACompliant, "Child under 13 with required consents should be COPPA compliant");
    }
    
    @Test
    @DisplayName("Should check COPPA compliance for children 13 and over")
    void testCOPPAComplianceOver13() {
        // Given
        ChildProfile child = createTestChild(14); // 13 or over
        
        // When
        boolean isCOPPACompliant = privacyComplianceService.isCOPPACompliant(child);
        
        // Then
        assertTrue(isCOPPACompliant, "Children 13 and over should be COPPA compliant without parental consent");
    }
    
    @Test
    @DisplayName("Should fail COPPA compliance when required consents missing")
    void testCOPPAComplianceFailure() {
        // Given
        ChildProfile child = createTestChild(8); // Under 13
        
        // Mock missing consents
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(), any()))
            .thenReturn(Optional.empty());
        
        // When
        boolean isCOPPACompliant = privacyComplianceService.isCOPPACompliant(child);
        
        // Then
        assertFalse(isCOPPACompliant, "Child under 13 without required consents should not be COPPA compliant");
    }
    
    @Test
    @DisplayName("Should check FERPA compliance when teacher email present")
    void testFERPAComplianceWithTeacher() {
        // Given
        ChildProfile child = createTestChild(10);
        child.setTeacherEmail("teacher@school.edu");
        
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.EDUCATIONAL_SHARING))
            .thenReturn(Optional.of(createValidConsent(child, ConsentType.EDUCATIONAL_SHARING)));
        
        // When
        boolean isFERPACompliant = privacyComplianceService.isFERPACompliant(child);
        
        // Then
        assertTrue(isFERPACompliant, "Child with teacher email and educational sharing consent should be FERPA compliant");
    }
    
    @Test
    @DisplayName("Should check FERPA compliance when no teacher email")
    void testFERPAComplianceWithoutTeacher() {
        // Given
        ChildProfile child = createTestChild(10);
        child.setTeacherEmail(null);
        
        // When
        boolean isFERPACompliant = privacyComplianceService.isFERPACompliant(child);
        
        // Then
        assertTrue(isFERPACompliant, "Child without teacher email should be FERPA compliant");
    }
    
    @Test
    @DisplayName("Should revoke all consents for child")
    void testRevokeAllConsents() {
        // Given
        ChildProfile child = createTestChild(8);
        List<ParentalConsent> consents = Arrays.asList(
            createValidConsent(child, ConsentType.PLATFORM_USAGE),
            createValidConsent(child, ConsentType.BEHAVIORAL_DATA),
            createValidConsent(child, ConsentType.EDUCATIONAL_SHARING)
        );
        
        when(consentRepository.findByChildAndRevokedFalse(child)).thenReturn(consents);
        
        // When
        privacyComplianceService.revokeAllConsents(child);
        
        // Then
        for (ParentalConsent consent : consents) {
            assertTrue(consent.getRevoked(), "All consents should be revoked");
            assertNotNull(consent.getRevokedDate(), "Revoked date should be set");
        }
        verify(consentRepository, times(3)).save(any(ParentalConsent.class));
    }
    
    @Test
    @DisplayName("Should validate privacy compliance successfully")
    void testValidatePrivacyComplianceSuccess() {
        // Given
        ChildProfile child = createTestChild(14); // Over 13, so COPPA compliant
        child.setTeacherEmail(null); // No teacher, so FERPA compliant
        
        // When & Then
        assertDoesNotThrow(() -> privacyComplianceService.validatePrivacyCompliance(child),
            "Privacy compliance validation should pass");
    }
    
    @Test
    @DisplayName("Should throw exception when COPPA compliance fails")
    void testValidatePrivacyComplianceCOPPAFailure() {
        // Given
        ChildProfile child = createTestChild(8); // Under 13
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(any(), any()))
            .thenReturn(Optional.empty()); // No consents
        
        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> privacyComplianceService.validatePrivacyCompliance(child));
        
        assertTrue(exception.getMessage().contains("COPPA compliance"));
    }
    
    @Test
    @DisplayName("Should throw exception when FERPA compliance fails")
    void testValidatePrivacyComplianceFERPAFailure() {
        // Given
        ChildProfile child = createTestChild(14); // COPPA compliant
        child.setTeacherEmail("teacher@school.edu"); // Has teacher but no educational sharing consent
        
        when(consentRepository.findByChildAndConsentTypeAndRevokedFalse(child, ConsentType.EDUCATIONAL_SHARING))
            .thenReturn(Optional.empty());
        
        // When & Then
        IllegalStateException exception = assertThrows(IllegalStateException.class,
            () -> privacyComplianceService.validatePrivacyCompliance(child));
        
        assertTrue(exception.getMessage().contains("FERPA compliance"));
    }
    
    @Test
    @DisplayName("Should initialize default retention policies")
    void testInitializeDefaultRetentionPolicies() {
        // Given
        when(retentionPolicyRepository.existsByDataType(anyString())).thenReturn(false);
        when(retentionPolicyRepository.save(any(DataRetentionPolicy.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        privacyComplianceService.initializeDefaultRetentionPolicies();
        
        // Then
        verify(retentionPolicyRepository, times(5)).save(any(DataRetentionPolicy.class));
        verify(retentionPolicyRepository).existsByDataType("CHILD_PROFILE");
        verify(retentionPolicyRepository).existsByDataType("BEHAVIORAL_DATA");
        verify(retentionPolicyRepository).existsByDataType("LEARNING_SESSION");
        verify(retentionPolicyRepository).existsByDataType("SENSORY_PROFILE");
        verify(retentionPolicyRepository).existsByDataType("PARENTAL_CONSENT");
    }
    
    @Test
    @DisplayName("Should not create retention policies if they already exist")
    void testInitializeRetentionPoliciesAlreadyExist() {
        // Given
        when(retentionPolicyRepository.existsByDataType(anyString())).thenReturn(true);
        
        // When
        privacyComplianceService.initializeDefaultRetentionPolicies();
        
        // Then
        verify(retentionPolicyRepository, never()).save(any(DataRetentionPolicy.class));
    }
    
    private ChildProfile createTestChild(int age) {
        ChildProfile child = new ChildProfile();
        child.setId(1L);
        child.setFirstName("Test Child");
        child.setAge(age);
        child.setNeurodivergences(Set.of(Neurodivergence.ADHD));
        child.setParentEmail("parent@example.com");
        return child;
    }
    
    private ParentalConsent createValidConsent(ChildProfile child, ConsentType consentType) {
        ParentalConsent consent = new ParentalConsent(child, "parent@example.com", consentType, true);
        consent.setExpiryDate(LocalDateTime.now().plusYears(1)); // Valid for 1 year
        return consent;
    }
}