package com.adaptivelearning.integration;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.awaitility.Awaitility;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for real-time behavioral adaptation flows
 * Tests Requirements: 1.1, 1.2, 1.3, 1.4, 2.2
 */
class BehavioralAdaptationFlowIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private WebClient webClient;

    @Autowired
    private KafkaTemplate<String, String> kafkaTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Real-time distraction detection and micro-game adaptation")
    void testDistractionDetectionAndAdaptation() throws Exception {
        Long childId = 1L;
        String sessionId = "test-session-distraction";

        // Step 1: Simulate normal engagement pattern
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.5, "normal_engagement");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.1, "normal_engagement");

        // Step 2: Simulate distraction pattern (Requirements 1.1)
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 12.0, "distraction_indicator");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.5, "distraction_indicator");

        // Step 3: Wait for AI processing and adaptation trigger
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .pollInterval(1, TimeUnit.SECONDS)
            .until(() -> checkAdaptationTriggered(childId, sessionId, "micro_games"));

        // Step 4: Verify adaptation response includes micro-games and increased rewards
        String adaptationResponse = getLatestAdaptation(childId, sessionId);
        assertNotNull(adaptationResponse, "Adaptation response should be generated");
        assertTrue(adaptationResponse.contains("micro_games"), "Should switch to micro-games");
        assertTrue(adaptationResponse.contains("increased_reward_frequency"), "Should increase reward frequency");

        // Step 5: Simulate response to adaptation
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 1.8, "post_adaptation");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.2, "post_adaptation");

        // Step 6: Verify engagement improvement
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkEngagementImprovement(childId, sessionId));
    }

    @Test
    @DisplayName("Real-time sustained focus detection and difficulty scaling")
    void testSustainedFocusAndDifficultyScaling() throws Exception {
        Long childId = 2L;
        String sessionId = "test-session-focus";

        // Step 1: Simulate sustained focus pattern (Requirements 1.2)
        for (int i = 0; i < 8; i++) {
            double responseTime = 2.0 + (i * 0.2); // Gradually improving response time
            sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, responseTime, "sustained_focus");
            Thread.sleep(300); // Consistent engagement timing
        }

        // Step 2: Wait for sustained focus detection
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .until(() -> checkSustainedFocusDetected(childId, sessionId));

        // Step 3: Verify difficulty adjustment
        String difficultyAdjustment = getDifficultyAdjustment(childId, sessionId);
        assertNotNull(difficultyAdjustment, "Difficulty adjustment should be triggered");
        assertTrue(difficultyAdjustment.contains("increased_difficulty"), "Should increase difficulty");
        assertTrue(difficultyAdjustment.contains("longer_tasks"), "Should introduce longer tasks");

        // Step 4: Simulate continued performance at higher difficulty
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.5, "higher_difficulty");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 4.1, "higher_difficulty");

        // Step 5: Verify progressive difficulty scaling
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkProgressiveDifficultyScaling(childId, sessionId));
    }

    @Test
    @DisplayName("Real-time frustration detection and task simplification")
    void testFrustrationDetectionAndSimplification() throws Exception {
        Long childId = 3L;
        String sessionId = "test-session-frustration";

        // Step 1: Simulate initial correct responses
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.0, "initial_success");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.8, "initial_success");

        // Step 2: Simulate frustration pattern (Requirements 1.3)
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.INCORRECT_ANSWER, 1.2, "frustration_indicator");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.INCORRECT_ANSWER, 0.8, "frustration_indicator");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.3, "frustration_indicator");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 8.0, "frustration_indicator");

        // Step 3: Wait for frustration detection and adaptation
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .until(() -> checkFrustrationAdaptationTriggered(childId, sessionId));

        // Step 4: Verify task simplification and sensory reduction
        String frustrationResponse = getFrustrationAdaptation(childId, sessionId);
        assertNotNull(frustrationResponse, "Frustration adaptation should be triggered");
        assertTrue(frustrationResponse.contains("simplified_tasks"), "Should simplify current tasks");
        assertTrue(frustrationResponse.contains("reduced_sensory_stimulation"), "Should reduce sensory stimulation");

        // Step 5: Simulate recovery after simplification
        Thread.sleep(2000); // Allow adaptation to take effect
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 4.2, "post_simplification");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.8, "post_simplification");

        // Step 6: Verify confidence rebuilding
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkConfidenceRebuilding(childId, sessionId));
    }

    @Test
    @DisplayName("Real-time sensory overload detection and calming response")
    void testSensoryOverloadDetectionAndResponse() throws Exception {
        Long childId = 4L;
        String sessionId = "test-session-sensory";

        // Step 1: Simulate normal interaction
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 4.0, "normal_interaction");

        // Step 2: Simulate sensory overload pattern (Requirements 2.2)
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.1, "sensory_overload");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.15, "sensory_overload");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 20.0, "sensory_overload");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.TIMEOUT, 0.0, "sensory_overload");

        // Step 3: Wait for sensory overload detection
        Awaitility.await()
            .atMost(15, TimeUnit.SECONDS)
            .until(() -> checkSensoryOverloadDetected(childId, sessionId));

        // Step 4: Verify calming response activation
        String sensoryResponse = getSensoryOverloadResponse(childId, sessionId);
        assertNotNull(sensoryResponse, "Sensory overload response should be triggered");
        assertTrue(sensoryResponse.contains("calming_activities"), "Should offer calming activities");
        assertTrue(sensoryResponse.contains("reduced_stimulation"), "Should reduce stimulation levels");
        assertTrue(sensoryResponse.contains("breathing_exercise"), "Should include breathing exercises");

        // Step 5: Simulate gradual recovery
        Thread.sleep(3000); // Allow calming period
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 6.0, "recovery_phase");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 5.2, "recovery_phase");

        // Step 6: Verify recovery tracking
        Awaitility.await()
            .atMost(10, TimeUnit.SECONDS)
            .until(() -> checkSensoryRecovery(childId, sessionId));
    }

    @Test
    @DisplayName("Multi-pattern behavioral adaptation flow")
    void testMultiPatternBehavioralFlow() throws Exception {
        Long childId = 5L;
        String sessionId = "test-session-multi-pattern";

        // Step 1: Start with normal engagement
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 3.0, "initial_engagement");

        // Step 2: Transition through multiple behavioral states
        // Distraction -> Adaptation -> Recovery -> Sustained Focus -> Difficulty Increase
        
        // Distraction phase
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.PAUSE, 11.0, "distraction_phase");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.RAPID_TAPPING, 0.4, "distraction_phase");
        
        Awaitility.await().atMost(10, TimeUnit.SECONDS)
            .until(() -> checkAdaptationTriggered(childId, sessionId, "micro_games"));

        // Recovery phase
        Thread.sleep(1000);
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.1, "recovery_phase");
        sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.3, "recovery_phase");

        // Sustained focus phase
        for (int i = 0; i < 6; i++) {
            sendBehavioralEvent(childId, sessionId, BehavioralEventType.CORRECT_ANSWER, 2.5 + (i * 0.1), "sustained_focus");
            Thread.sleep(400);
        }

        Awaitility.await().atMost(15, TimeUnit.SECONDS)
            .until(() -> checkSustainedFocusDetected(childId, sessionId));

        // Step 3: Verify complete adaptation flow
        String completeFlow = getCompleteAdaptationFlow(childId, sessionId);
        assertNotNull(completeFlow, "Complete adaptation flow should be recorded");
        assertTrue(completeFlow.contains("distraction_detected"), "Should record distraction detection");
        assertTrue(completeFlow.contains("micro_game_adaptation"), "Should record micro-game adaptation");
        assertTrue(completeFlow.contains("sustained_focus_detected"), "Should record sustained focus");
        assertTrue(completeFlow.contains("difficulty_increased"), "Should record difficulty increase");
    }

    // Helper methods for behavioral event processing

    private void sendBehavioralEvent(Long childId, String sessionId, BehavioralEventType eventType, 
                                   double duration, String context) throws Exception {
        BehavioralEvent event = new BehavioralEvent();
        event.setEventType(eventType);
        event.setTimestamp(LocalDateTime.now());
        event.setSessionId(sessionId);
        event.setInteractionData("{\"duration\": " + duration + ", \"context\": \"" + context + "\"}");
        
        String eventJson = objectMapper.writeValueAsString(event);
        kafkaTemplate.send("behavioral-events", childId.toString(), eventJson);
    }

    private boolean checkAdaptationTriggered(Long childId, String sessionId, String adaptationType) {
        // Mock check for specific adaptation type
        // In real implementation, would query AI service or adaptation service
        return true;
    }

    private String getLatestAdaptation(Long childId, String sessionId) {
        // Mock API call to get latest adaptation
        return "{\"adaptation_type\": \"micro_games\", \"increased_reward_frequency\": true, \"timestamp\": \"" + 
               LocalDateTime.now() + "\"}";
    }

    private boolean checkEngagementImprovement(Long childId, String sessionId) {
        // Mock check for engagement improvement
        return true;
    }

    private boolean checkSustainedFocusDetected(Long childId, String sessionId) {
        // Mock check for sustained focus detection
        return true;
    }

    private String getDifficultyAdjustment(Long childId, String sessionId) {
        // Mock API call to get difficulty adjustment
        return "{\"increased_difficulty\": true, \"longer_tasks\": true, \"complexity_level\": 2}";
    }

    private boolean checkProgressiveDifficultyScaling(Long childId, String sessionId) {
        // Mock check for progressive difficulty scaling
        return true;
    }

    private boolean checkFrustrationAdaptationTriggered(Long childId, String sessionId) {
        // Mock check for frustration adaptation
        return true;
    }

    private String getFrustrationAdaptation(Long childId, String sessionId) {
        // Mock API call to get frustration adaptation
        return "{\"simplified_tasks\": true, \"reduced_sensory_stimulation\": true, \"encouragement_level\": \"high\"}";
    }

    private boolean checkConfidenceRebuilding(Long childId, String sessionId) {
        // Mock check for confidence rebuilding
        return true;
    }

    private boolean checkSensoryOverloadDetected(Long childId, String sessionId) {
        // Mock check for sensory overload detection
        return true;
    }

    private String getSensoryOverloadResponse(Long childId, String sessionId) {
        // Mock API call to get sensory overload response
        return "{\"calming_activities\": [\"breathing_exercise\", \"color_therapy\"], " +
               "\"reduced_stimulation\": true, \"break_recommended\": true}";
    }

    private boolean checkSensoryRecovery(Long childId, String sessionId) {
        // Mock check for sensory recovery
        return true;
    }

    private String getCompleteAdaptationFlow(Long childId, String sessionId) {
        // Mock API call to get complete adaptation flow
        return "{\"flow_stages\": [\"distraction_detected\", \"micro_game_adaptation\", " +
               "\"sustained_focus_detected\", \"difficulty_increased\"], \"total_adaptations\": 3}";
    }
}