package com.adaptivelearning.users.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.DataRetentionPolicy;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.users.repository.ChildProfileRepository;
import com.adaptivelearning.users.repository.DataRetentionPolicyRepository;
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
 * Service for automatically purging expired data according to retention policies
 */
@Service
@Transactional
public class DataPurgingService {
    
    private static final Logger logger = LoggerFactory.getLogger(DataPurgingService.class);
    
    @Autowired
    private DataRetentionPolicyRepository retentionPolicyRepository;
    
    @Autowired
    private ChildProfileRepository childProfileRepository;
    
    @Autowired
    private UserService userService;
    
    /**
     * Scheduled task to purge expired data
     * Runs daily at 3 AM
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void purgeExpiredData() {
        logger.info("Starting scheduled data purging process");
        
        try {
            purgeExpiredBehavioralData();
            purgeExpiredLearningSessionData();
            purgeExpiredChildProfiles();
            
            logger.info("Completed scheduled data purging process");
            
        } catch (Exception e) {
            logger.error("Error during data purging process", e);
        }
    }
    
    /**
     * Purges expired behavioral event data
     */
    public void purgeExpiredBehavioralData() {
        Optional<DataRetentionPolicy> policy = retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA");
        
        if (policy.isEmpty()) {
            logger.warn("No retention policy found for BEHAVIORAL_DATA");
            return;
        }
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(policy.get().getRetentionPeriodDays());
        logger.info("Purging behavioral data older than {}", cutoffDate);
        
        List<ChildProfile> children = childProfileRepository.findAll();
        int totalPurged = 0;
        
        for (ChildProfile child : children) {
            List<BehavioralEvent> expiredEvents = child.getBehavioralEvents().stream()
                .filter(event -> event.getTimestamp().isBefore(cutoffDate))
                .toList();
            
            if (!expiredEvents.isEmpty()) {
                child.getBehavioralEvents().removeAll(expiredEvents);
                childProfileRepository.save(child);
                totalPurged += expiredEvents.size();
                
                logger.debug("Purged {} expired behavioral events for child {}", 
                    expiredEvents.size(), child.getId());
            }
        }
        
        logger.info("Purged {} total expired behavioral events", totalPurged);
    }
    
    /**
     * Purges expired learning session data
     */
    public void purgeExpiredLearningSessionData() {
        Optional<DataRetentionPolicy> policy = retentionPolicyRepository.findByDataType("LEARNING_SESSION");
        
        if (policy.isEmpty()) {
            logger.warn("No retention policy found for LEARNING_SESSION");
            return;
        }
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(policy.get().getRetentionPeriodDays());
        logger.info("Purging learning session data older than {}", cutoffDate);
        
        List<ChildProfile> children = childProfileRepository.findAll();
        int totalPurged = 0;
        
        for (ChildProfile child : children) {
            List<LearningSession> expiredSessions = child.getLearningSessions().stream()
                .filter(session -> session.getStartTime().isBefore(cutoffDate))
                .toList();
            
            if (!expiredSessions.isEmpty()) {
                child.getLearningSessions().removeAll(expiredSessions);
                childProfileRepository.save(child);
                totalPurged += expiredSessions.size();
                
                logger.debug("Purged {} expired learning sessions for child {}", 
                    expiredSessions.size(), child.getId());
            }
        }
        
        logger.info("Purged {} total expired learning sessions", totalPurged);
    }
    
    /**
     * Purges expired child profiles (inactive profiles past retention period)
     */
    public void purgeExpiredChildProfiles() {
        Optional<DataRetentionPolicy> policy = retentionPolicyRepository.findByDataType("CHILD_PROFILE");
        
        if (policy.isEmpty()) {
            logger.warn("No retention policy found for CHILD_PROFILE");
            return;
        }
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(policy.get().getRetentionPeriodDays());
        logger.info("Checking for child profiles to purge (inactive since {})", cutoffDate);
        
        List<ChildProfile> inactiveProfiles = childProfileRepository.findInactiveProfilesOlderThan(cutoffDate);
        
        for (ChildProfile profile : inactiveProfiles) {
            // Additional safety check - only purge if explicitly marked for deletion
            if (profile.getActive() == false && profile.getUpdatedAt().isBefore(cutoffDate)) {
                
                logger.warn("Purging inactive child profile {} (last updated: {})", 
                    profile.getId(), profile.getUpdatedAt());
                
                // This is a destructive operation - in production, consider soft delete or archiving
                childProfileRepository.delete(profile);
            }
        }
        
        logger.info("Purged {} inactive child profiles", inactiveProfiles.size());
    }
    
    /**
     * Manually triggers data purging for a specific data type
     */
    public void purgeDataByType(String dataType) {
        logger.info("Manual data purging requested for type: {}", dataType);
        
        switch (dataType.toUpperCase()) {
            case "BEHAVIORAL_DATA":
                purgeExpiredBehavioralData();
                break;
            case "LEARNING_SESSION":
                purgeExpiredLearningSessionData();
                break;
            case "CHILD_PROFILE":
                purgeExpiredChildProfiles();
                break;
            default:
                logger.warn("Unknown data type for purging: {}", dataType);
        }
    }
    
    /**
     * Gets statistics about data that would be purged (dry run)
     */
    public DataPurgingStats getDataPurgingStats() {
        DataPurgingStats stats = new DataPurgingStats();
        
        // Calculate behavioral data to be purged
        Optional<DataRetentionPolicy> behavioralPolicy = retentionPolicyRepository.findByDataType("BEHAVIORAL_DATA");
        if (behavioralPolicy.isPresent()) {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(behavioralPolicy.get().getRetentionPeriodDays());
            stats.setBehavioralEventsToDelete(countExpiredBehavioralEvents(cutoffDate));
        }
        
        // Calculate learning session data to be purged
        Optional<DataRetentionPolicy> sessionPolicy = retentionPolicyRepository.findByDataType("LEARNING_SESSION");
        if (sessionPolicy.isPresent()) {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(sessionPolicy.get().getRetentionPeriodDays());
            stats.setLearningSessionsToDelete(countExpiredLearningSessions(cutoffDate));
        }
        
        // Calculate child profiles to be purged
        Optional<DataRetentionPolicy> profilePolicy = retentionPolicyRepository.findByDataType("CHILD_PROFILE");
        if (profilePolicy.isPresent()) {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(profilePolicy.get().getRetentionPeriodDays());
            stats.setChildProfilesToDelete(countInactiveProfiles(cutoffDate));
        }
        
        return stats;
    }
    
    private long countExpiredBehavioralEvents(LocalDateTime cutoffDate) {
        return childProfileRepository.findAll().stream()
            .flatMap(child -> child.getBehavioralEvents().stream())
            .filter(event -> event.getTimestamp().isBefore(cutoffDate))
            .count();
    }
    
    private long countExpiredLearningSessions(LocalDateTime cutoffDate) {
        return childProfileRepository.findAll().stream()
            .flatMap(child -> child.getLearningSessions().stream())
            .filter(session -> session.getStartTime().isBefore(cutoffDate))
            .count();
    }
    
    private long countInactiveProfiles(LocalDateTime cutoffDate) {
        return childProfileRepository.findInactiveProfilesOlderThan(cutoffDate).size();
    }
    
    /**
     * Statistics about data purging
     */
    public static class DataPurgingStats {
        private long behavioralEventsToDelete;
        private long learningSessionsToDelete;
        private long childProfilesToDelete;
        
        // Getters and setters
        public long getBehavioralEventsToDelete() {
            return behavioralEventsToDelete;
        }
        
        public void setBehavioralEventsToDelete(long behavioralEventsToDelete) {
            this.behavioralEventsToDelete = behavioralEventsToDelete;
        }
        
        public long getLearningSessionsToDelete() {
            return learningSessionsToDelete;
        }
        
        public void setLearningSessionsToDelete(long learningSessionsToDelete) {
            this.learningSessionsToDelete = learningSessionsToDelete;
        }
        
        public long getChildProfilesToDelete() {
            return childProfilesToDelete;
        }
        
        public void setChildProfilesToDelete(long childProfilesToDelete) {
            this.childProfilesToDelete = childProfilesToDelete;
        }
    }
}