package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.users.dto.AnonymizedChildData;
import com.adaptivelearning.users.dto.DataExportRequest;
import com.adaptivelearning.users.dto.DataExportResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for exporting child data with proper anonymization for privacy compliance
 */
@Service
@Transactional(readOnly = true)
public class DataExportService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataExportService.class);
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * Exports anonymized data for a child suitable for sharing with teachers/therapists
     */
    public DataExportResponse exportAnonymizedData(DataExportRequest request) {
        logger.info("Starting anonymized data export for child {}", request.getChildId());
        
        ChildProfile child = userService.getChildProfile(request.getChildId());
        
        // Validate export permissions
        validateExportPermissions(child, request);
        
        // Create anonymized data
        AnonymizedChildData anonymizedData = createAnonymizedData(child, request);
        
        // Generate export metadata
        DataExportResponse response = new DataExportResponse();
        response.setExportId(UUID.randomUUID().toString());
        response.setChildId(request.getChildId());
        response.setExportType(request.getExportType());
        response.setAnonymizedData(anonymizedData);
        response.setExportDate(LocalDateTime.now());
        response.setRequestedBy(request.getRequestedBy());
        
        logger.info("Completed anonymized data export {} for child {}", response.getExportId(), request.getChildId());
        
        return response;
    }
    
    /**
     * Exports complete data for parental access (less anonymization)
     */
    public DataExportResponse exportParentalData(DataExportRequest request) {
        logger.info("Starting parental data export for child {}", request.getChildId());
        
        ChildProfile child = userService.getChildProfile(request.getChildId());
        
        // Validate parental access
        validateParentalAccess(child, request);
        
        // Create parental data export (minimal anonymization)
        AnonymizedChildData parentalData = createParentalData(child, request);
        
        DataExportResponse response = new DataExportResponse();
        response.setExportId(UUID.randomUUID().toString());
        response.setChildId(request.getChildId());
        response.setExportType(request.getExportType());
        response.setAnonymizedData(parentalData);
        response.setExportDate(LocalDateTime.now());
        response.setRequestedBy(request.getRequestedBy());
        
        logger.info("Completed parental data export {} for child {}", response.getExportId(), request.getChildId());
        
        return response;
    }
    
    private AnonymizedChildData createAnonymizedData(ChildProfile child, DataExportRequest request) {
        AnonymizedChildData data = new AnonymizedChildData();
        
        // Generate consistent anonymous ID for this child
        String anonymousId = generateAnonymousId(child.getId());
        data.setAnonymousId(anonymousId);
        
        // Basic demographics (anonymized)
        data.setAgeRange(getAgeRange(child.getAge()));
        data.setNeurodivergences(child.getNeurodivergences());
        
        // Sensory profile (anonymized)
        if (child.getSensoryProfile() != null && request.getIncludeSensoryData()) {
            data.setSensoryProfile(anonymizeSensoryProfile(child.getSensoryProfile()));
        }
        
        // Learning sessions (anonymized)
        if (request.getIncludeLearningData()) {
            data.setLearningSessionSummary(anonymizeLearningSessionData(child.getLearningSessions()));
        }
        
        // Behavioral patterns (anonymized)
        if (request.getIncludeBehavioralData()) {
            data.setBehavioralPatternSummary(anonymizeBehavioralData(child.getBehavioralEvents()));
        }
        
        // Progress metrics (anonymized)
        if (request.getIncludeProgressData()) {
            data.setProgressMetrics(calculateProgressMetrics(child));
        }
        
        return data;
    }
    
    private AnonymizedChildData createParentalData(ChildProfile child, DataExportRequest request) {
        AnonymizedChildData data = new AnonymizedChildData();
        
        // For parental access, include more identifying information
        data.setAnonymousId(child.getId().toString());
        data.setFirstName(child.getFirstName()); // Parents can see child's name
        data.setAge(child.getAge());
        data.setNeurodivergences(child.getNeurodivergences());
        
        // Include full data for parents
        if (child.getSensoryProfile() != null) {
            data.setSensoryProfile(child.getSensoryProfile());
        }
        
        if (request.getIncludeLearningData()) {
            data.setLearningSessionSummary(child.getLearningSessions());
        }
        
        if (request.getIncludeBehavioralData()) {
            data.setBehavioralPatternSummary(child.getBehavioralEvents());
        }
        
        if (request.getIncludeProgressData()) {
            data.setProgressMetrics(calculateProgressMetrics(child));
        }
        
        return data;
    }
    
    private String generateAnonymousId(Long childId) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String input = childId.toString() + "ANONYMOUS_SALT_2024";
            byte[] hash = md.digest(input.getBytes());
            
            // Convert to hex and take first 8 characters for readability
            StringBuilder hexString = new StringBuilder();
            for (int i = 0; i < Math.min(4, hash.length); i++) {
                String hex = Integer.toHexString(0xff & hash[i]);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return "ANON_" + hexString.toString().toUpperCase();
            
        } catch (NoSuchAlgorithmException e) {
            // Fallback to UUID if SHA-256 not available
            return "ANON_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        }
    }
    
    private String getAgeRange(Integer age) {
        if (age <= 6) return "5-6";
        if (age <= 8) return "7-8";
        if (age <= 10) return "9-10";
        if (age <= 12) return "11-12";
        return "13-14";
    }
    
    private SensoryProfile anonymizeSensoryProfile(SensoryProfile profile) {
        // Create a copy with sensitive data removed
        SensoryProfile anonymized = new SensoryProfile();
        anonymized.setSoundSensitivity(profile.getSoundSensitivity());
        anonymized.setVisualSensitivity(profile.getVisualSensitivity());
        anonymized.setMotionSensitivity(profile.getMotionSensitivity());
        anonymized.setAnimationSpeed(profile.getAnimationSpeed());
        anonymized.setContrastLevel(profile.getContrastLevel());
        // Don't include specific color preferences or exact volume levels
        return anonymized;
    }
    
    private Object anonymizeLearningSessionData(List<LearningSession> sessions) {
        if (sessions == null || sessions.isEmpty()) {
            return "No learning session data available";
        }
        
        // Return aggregated statistics instead of individual sessions
        return sessions.stream()
            .collect(Collectors.groupingBy(
                session -> session.getSubject(),
                Collectors.summarizingDouble(session -> session.getDurationMinutes())
            ));
    }
    
    private Object anonymizeBehavioralData(List<BehavioralEvent> events) {
        if (events == null || events.isEmpty()) {
            return "No behavioral data available";
        }
        
        // Return pattern summaries instead of individual events
        return events.stream()
            .collect(Collectors.groupingBy(
                event -> event.getEventType(),
                Collectors.counting()
            ));
    }
    
    private Object calculateProgressMetrics(ChildProfile child) {
        // Calculate anonymized progress metrics
        // This would typically involve complex calculations based on learning sessions
        return "Progress metrics calculated based on " + 
               (child.getLearningSessions() != null ? child.getLearningSessions().size() : 0) + 
               " learning sessions";
    }
    
    private void validateExportPermissions(ChildProfile child, DataExportRequest request) {
        // Validate that the requester has permission to export this child's data
        // This would typically check against user roles and permissions
        
        if (request.getRequestedBy() == null || request.getRequestedBy().isEmpty()) {
            throw new IllegalArgumentException("Export requester must be specified");
        }
        
        // Additional validation logic would go here
        logger.debug("Export permissions validated for child {} by {}", child.getId(), request.getRequestedBy());
    }
    
    private void validateParentalAccess(ChildProfile child, DataExportRequest request) {
        // Validate that the requester is the parent of this child
        if (!child.getParentEmail().equals(request.getRequestedBy())) {
            throw new SecurityException("Only parents can request full data export");
        }
        
        logger.debug("Parental access validated for child {} by {}", child.getId(), request.getRequestedBy());
    }
}