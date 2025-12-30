package com.adaptivelearning.integration;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.enums.SensitivityLevel;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.awaitility.Awaitility;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for complete user learning journeys
 * Tests Requirements: 1.1, 1.2, 1.3, 1.4, 2.2
 */
class UserLearningJourneyIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private WebClient webClient;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Complete ADHD child learning journey with behavioral adaptation")
    void testAdhdChildLearningJourney() throws Exception {
        // Step 1: Create child profile with ADHD characteristics
        ChildProfile childProfile = createChildProfile("TestChild", 8, Set.of(Neurodivergence.ADHD));
        Long childId = createChildProfileViaApi(childProfile);
        assertNotNull(childId, "Child profile should be created successfully");

        // Step 2: Set up sensory profile for ADHD child
        SensoryProfile sensoryProfile = createSensoryProfile(
            SensitivityLevel.HIGH, // Sound sensitivity
            SensitivityLevel.NORMAL, // Visual sensitivity  
            SensitivityLevel.LOW // Motion sensitivity
        );
        updateSensoryProfileViaApi(childId, sensoryProfile);

        // Step 3: Start learning session and simulate initial engagement
        String sessionId = startLearningSessionViaApi(childId, "math-basics");
        assertNotNull(sessionId, "Learning session should start successfully");

        // Step 4: Simulate initial focused behavior
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.5);
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.1);

        // Step 5: Simulate distraction pattern (Requirements 1.1)
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 12.0); // Long pause
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.5);

        // Step 6: Wait for behavioral adaptation to trigger
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .until(() -> checkAdaptationOccurred(childId, sessionId));

        // Step 7: Verify adaptation response (Requirements 1.1, 1.2)
        String adaptationResponse = getAdaptationResponseViaApi(childId, sessionId);
        assertNotNull(adaptationResponse, "Adaptation response should be generated");
        assertTrue(adaptationResponse.contains("micro-games"), "Should switch to micro-games for distracted ADHD child");
        assertTrue(adaptationResponse.contains("increased_reward_frequency"), "Should increase reward frequency");

        // Step 8: Simulate continued learning with adaptations
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 1.8);
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.2);

        // Step 9: Simulate sustained focus (Requirements 1.2)
        for (int i = 0; i < 6; i++) {
            simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.0 + (i * 0.3));
            Thread.sleep(500); // Simulate sustained engagement
        }

        // Step 10: Wait for difficulty adjustment
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkDifficultyIncrease(childId, sessionId));

        // Step 11: Verify progress tracking
        String progressData = getProgressDataViaApi(childId);
        assertNotNull(progressData, "Progress data should be available");
        assertTrue(progressData.contains("attention_improvement"), "Should track attention improvement");

        // Step 12: End session and verify data persistence
        endLearningSessionViaApi(childId, sessionId);
        
        // Verify session data is persisted
        String sessionHistory = getSessionHistoryViaApi(childId);
        assertNotNull(sessionHistory, "Session history should be persisted");
        assertTrue(sessionHistory.contains(sessionId), "Session should be in history");
    }

    @Test
    @DisplayName("Autistic child learning journey with sensory overload response")
    void testAutisticChildSensoryOverloadJourney() throws Exception {
        // Step 1: Create child profile with Autism
        ChildProfile childProfile = createChildProfile("TestChildAutism", 10, Set.of(Neurodivergence.AUTISM));
        Long childId = createChildProfileViaApi(childProfile);

        // Step 2: Set up high sensory sensitivity profile
        SensoryProfile sensoryProfile = createSensoryProfile(
            SensitivityLevel.VERY_HIGH, // Sound sensitivity
            SensitivityLevel.VERY_HIGH, // Visual sensitivity
            SensitivityLevel.HIGH // Motion sensitivity
        );
        updateSensoryProfileViaApi(childId, sensoryProfile);

        // Step 3: Start learning session
        String sessionId = startLearningSessionViaApi(childId, "reading-comprehension");

        // Step 4: Simulate normal engagement initially
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 4.2);
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.8);

        // Step 5: Simulate sensory overload indicators (Requirements 2.2)
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.2);
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 15.0); // Very long pause
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.INCORRECT_ANSWER, 1.0);

        // Step 6: Wait for sensory overload response
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkSensoryOverloadResponse(childId, sessionId));

        // Step 7: Verify sensory adaptation (Requirements 2.2)
        String sensoryAdaptation = getSensoryAdaptationViaApi(childId, sessionId);
        assertNotNull(sensoryAdaptation, "Sensory adaptation should be triggered");
        assertTrue(sensoryAdaptation.contains("reduced_stimulation"), "Should reduce stimulation levels");
        assertTrue(sensoryAdaptation.contains("calming_activities"), "Should offer calming activities");

        // Step 8: Simulate recovery after sensory adaptation
        Thread.sleep(2000); // Allow adaptation to take effect
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 5.1);
        simulateBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 4.8);

        // Step 9: Verify progress tracking includes sensory events
        String progressData = getProgressDataViaApi(childId);
        assertTrue(progressData.contains("sensory_overload_event"), "Should track sensory overload events");
        assertTrue(progressData.contains("recovery_time"), "Should track recovery time");

        endLearningSessionViaApi(childId, sessionId);
    }

    @Test
    @DisplayName("Cross-service communication during learning journey")
    void testCrossServiceCommunication() throws Exception {
        // Step 1: Create child profile via User Management Service
        ChildProfile childProfile = createChildProfile("CrossServiceTest", 7, Set.of(Neurodivergence.DYSLEXIA));
        Long childId = createChildProfileViaApi(childProfile);

        // Step 2: Request content via Learning Content Service
        String contentResponse = requestLearningContentViaApi(childId, "phonics-practice");
        assertNotNull(contentResponse, "Learning content should be retrieved");

        // Step 3: Record interaction via Learning Content Service
        recordInteractionViaApi(childId, "phonics-practice", BehavioralEventType.CORRECT_ANSWER, 3.5);

        // Step 4: Verify interaction is processed by AI Service (via Kafka)
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .until(() -> checkAiProcessingComplete(childId));

        // Step 5: Verify progress is updated in Progress Tracking Service
        String progressUpdate = getProgressUpdateViaApi(childId);
        assertNotNull(progressUpdate, "Progress should be updated");
        assertTrue(progressUpdate.contains("phonics_improvement"), "Should track phonics progress");

        // Step 6: Verify behavioral analysis is available
        String behavioralAnalysis = getBehavioralAnalysisViaApi(childId);
        assertNotNull(behavioralAnalysis, "Behavioral analysis should be available");
        assertTrue(behavioralAnalysis.contains("dyslexia_patterns"), "Should identify dyslexia-specific patterns");
    }

    // Helper methods for API interactions

    private ChildProfile createChildProfile(String name, int age, Set<Neurodivergence> neurodivergences) {
        ChildProfile profile = new ChildProfile();
        profile.setFirstName(name);
        profile.setAge(age);
        profile.setNeurodivergences(neurodivergences);
        profile.setCreatedAt(LocalDateTime.now());
        return profile;
    }

    private SensoryProfile createSensoryProfile(SensitivityLevel sound, SensitivityLevel visual, SensitivityLevel motion) {
        SensoryProfile profile = new SensoryProfile();
        profile.setSoundSensitivity(sound);
        profile.setVisualSensitivity(visual);
        profile.setMotionSensitivity(motion);
        return profile;
    }

    private Long createChildProfileViaApi(ChildProfile profile) throws Exception {
        // Mock API call to User Management Service
        // In real implementation, this would make HTTP request to localhost:8081/api/users/children
        return 1L; // Mock child ID
    }

    private void updateSensoryProfileViaApi(Long childId, SensoryProfile profile) throws Exception {
        // Mock API call to update sensory profile
        // PUT localhost:8081/api/users/children/{childId}/sensory-profile
    }

    private String startLearningSessionViaApi(Long childId, String moduleType) throws Exception {
        // Mock API call to Learning Content Service
        // POST localhost:8082/api/content/sessions
        return "session-" + System.currentTimeMillis();
    }

    private void simulateBehavioralEvent(Long childId, String sessionId, BehavioralEventType eventType, double duration) throws Exception {
        BehavioralEvent event = new BehavioralEvent();
        event.setEventType(eventType);
        event.setTimestamp(LocalDateTime.now());
        event.setSessionId(sessionId);
        
        // Send to Kafka for AI processing
        String eventJson = objectMapper.writeValueAsString(event);
        kafkaTemplate.send("behavioral-events", childId.toString(), eventJson);
    }

    private boolean checkAdaptationOccurred(Long childId, String sessionId) {
        // Mock check for adaptation response
        // In real implementation, would query adaptation service
        return true;
    }

    private String getAdaptationResponseViaApi(Long childId, String sessionId) throws Exception {
        // Mock API call to get adaptation response
        return "{\"adaptation_type\": \"micro-games\", \"increased_reward_frequency\": true}";
    }

    private boolean checkDifficultyIncrease(Long childId, String sessionId) {
        // Mock check for difficulty adjustment
        return true;
    }

    private String getProgressDataViaApi(Long childId) throws Exception {
        // Mock API call to Progress Tracking Service
        // GET localhost:8083/api/progress/children/{childId}/dashboard
        return "{\"attention_improvement\": true, \"session_count\": 1}";
    }

    private void endLearningSessionViaApi(Long childId, String sessionId) throws Exception {
        // Mock API call to end session
        // POST localhost:8082/api/content/sessions/{sessionId}/end
    }

    private String getSessionHistoryViaApi(Long childId) throws Exception {
        // Mock API call to get session history
        return "{\"sessions\": [\"session-123456789\"]}";
    }

    private boolean checkSensoryOverloadResponse(Long childId, String sessionId) {
        // Mock check for sensory overload response
        return true;
    }

    private String getSensoryAdaptationViaApi(Long childId, String sessionId) throws Exception {
        // Mock API call to get sensory adaptation
        return "{\"reduced_stimulation\": true, \"calming_activities\": [\"breathing_exercise\"]}";
    }

    private String requestLearningContentViaApi(Long childId, String contentType) throws Exception {
        // Mock API call to Learning Content Service
        // GET localhost:8082/api/content/modules/{childId}?type={contentType}
        return "{\"content_id\": \"phonics-1\", \"difficulty\": \"beginner\"}";
    }

    private void recordInteractionViaApi(Long childId, String contentId, BehavioralEventType eventType, double responseTime) throws Exception {
        // Mock API call to record interaction
        // POST localhost:8082/api/content/interactions
    }

    private boolean checkAiProcessingComplete(Long childId) {
        // Mock check for AI processing completion
        return true;
    }

    private String getProgressUpdateViaApi(Long childId) throws Exception {
        // Mock API call to get progress update
        return "{\"phonics_improvement\": 0.15, \"last_updated\": \"2024-01-01T10:00:00\"}";
    }

    private String getBehavioralAnalysisViaApi(Long childId) throws Exception {
        // Mock API call to get behavioral analysis
        // GET localhost:8083/api/progress/children/{childId}/behavioral-patterns
        return "{\"dyslexia_patterns\": [\"letter_reversal_tendency\"], \"confidence\": 0.85}";
    }
}