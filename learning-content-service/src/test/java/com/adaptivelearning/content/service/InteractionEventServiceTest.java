package com.adaptivelearning.content.service;

import com.adaptivelearning.content.dto.InteractionEventRequest;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
class InteractionEventServiceTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private InteractionEventService interactionEventService;

    private InteractionEventRequest testRequest;

    @BeforeEach
    void setUp() {
        testRequest = new InteractionEventRequest();
        testRequest.setChildId(1L);
        testRequest.setSessionId("session-123");
        testRequest.setEventType(BehavioralEventType.CORRECT_ANSWER);
        testRequest.setLearningModuleId("module-1");
        testRequest.setActivityId("activity-1");
        testRequest.setDurationMs(5000L);
        testRequest.setResponseTimeMs(2000L);
        testRequest.setAccuracy(0.85);
        testRequest.setTimestamp(LocalDateTime.now());

        Map<String, Object> interactionData = new HashMap<>();
        interactionData.put("clickCount", 3);
        interactionData.put("correctAnswer", "B");
        testRequest.setInteractionData(interactionData);

        Map<String, Object> contextData = new HashMap<>();
        contextData.put("difficulty", "NORMAL");
        contextData.put("attempts", 1);
        testRequest.setContextData(contextData);
    }

    @Test
    void testRecordInteractionSuccess() {
        // Arrange
        try {
            when(objectMapper.writeValueAsString(any())).thenReturn("{\"test\":\"data\"}");
        } catch (JsonProcessingException e) {
            fail("Test setup failed");
        }
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(null);

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
        try {
            verify(objectMapper, times(2)).writeValueAsString(any());
        } catch (JsonProcessingException e) {
            fail("Verification failed");
        }
    }

    @Test
    void testRecordInteractionWithNullData() {
        // Arrange
        testRequest.setInteractionData(null);
        testRequest.setContextData(null);

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
        try {
            verify(objectMapper, never()).writeValueAsString(any());
        } catch (JsonProcessingException e) {
            fail("Verification failed");
        }
    }

    @Test
    void testRecordInteractionHandlesException() {
        // Arrange - simulate a runtime exception during JSON processing
        when(kafkaTemplate.send(any(), any(), any())).thenThrow(new RuntimeException("Kafka error"));

        // Act - should not throw exception (service should handle gracefully)
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert - Kafka send was attempted
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testRecordInteractionWithDifferentEventTypes() {
        // Test distraction detected
        testRequest.setEventType(BehavioralEventType.DISTRACTION_DETECTED);
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Test frustration detected
        testRequest.setEventType(BehavioralEventType.FRUSTRATION_DETECTED);
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Test sensory overload
        testRequest.setEventType(BehavioralEventType.SENSORY_OVERLOAD);
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Verify Kafka was called for each event
        verify(kafkaTemplate, times(3)).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testRecordInteractionWithLowAccuracy() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.INCORRECT_ANSWER);
        testRequest.setAccuracy(0.2); // Very low accuracy should trigger adaptation

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testRecordInteractionWithLongResponseTime() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.TIMEOUT);
        testRequest.setResponseTimeMs(35000L); // Very long response time should trigger adaptation

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testBehavioralAnalysisForDistractionEvent() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.DISTRACTION_DETECTED);
        testRequest.setDurationMs(2000L); // Short attention span

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert - should trigger adaptation analysis
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testBehavioralAnalysisForFrustrationEvent() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.FRUSTRATION_DETECTED);
        testRequest.setAccuracy(0.1); // Very low accuracy indicating frustration

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert - should trigger adaptation analysis
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testBehavioralAnalysisForSensoryOverload() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.SENSORY_OVERLOAD);
        Map<String, Object> contextData = new HashMap<>();
        contextData.put("visualStimulation", "high");
        contextData.put("audioLevel", "loud");
        testRequest.setContextData(contextData);

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert - should trigger immediate adaptation
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testInteractionEventProcessingForSuccessfulLearning() {
        // Arrange
        testRequest.setEventType(BehavioralEventType.CORRECT_ANSWER);
        testRequest.setAccuracy(0.95); // High accuracy
        testRequest.setResponseTimeMs(3000L); // Good response time

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testInteractionEventWithComplexInteractionData() {
        // Arrange
        Map<String, Object> complexInteractionData = new HashMap<>();
        complexInteractionData.put("mouseMovements", Arrays.asList("click", "drag", "release"));
        complexInteractionData.put("keystrokes", 15);
        complexInteractionData.put("scrollEvents", 3);
        complexInteractionData.put("focusChanges", 2);
        testRequest.setInteractionData(complexInteractionData);

        try {
            when(objectMapper.writeValueAsString(any())).thenReturn("{\"complex\":\"data\"}");
        } catch (JsonProcessingException e) {
            fail("Test setup failed");
        }

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
        try {
            verify(objectMapper, times(2)).writeValueAsString(any());
        } catch (JsonProcessingException e) {
            fail("Verification failed");
        }
    }

    @Test
    void testAdaptationTriggeringLogic() {
        // Test various scenarios that should trigger adaptation

        // Scenario 1: Rapid tapping (indicates frustration/hyperactivity)
        testRequest.setEventType(BehavioralEventType.RAPID_TAPPING);
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Scenario 2: Very low accuracy
        testRequest.setEventType(BehavioralEventType.INCORRECT_ANSWER);
        testRequest.setAccuracy(0.2); // Below 0.3 threshold
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Scenario 3: Very long response time
        testRequest.setEventType(BehavioralEventType.TIMEOUT);
        testRequest.setResponseTimeMs(35000L); // Above 30 second threshold
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(testRequest);
        });

        // Assert all scenarios triggered Kafka events
        verify(kafkaTemplate, times(3)).send(eq("behavioral-events"), eq("1"), any());
    }

    @Test
    void testInteractionEventWithMissingOptionalFields() {
        // Arrange - create minimal request with only required fields
        InteractionEventRequest minimalRequest = new InteractionEventRequest();
        minimalRequest.setChildId(1L);
        minimalRequest.setSessionId("session-minimal");
        minimalRequest.setEventType(BehavioralEventType.CORRECT_ANSWER);
        // No optional fields set

        // Act
        assertDoesNotThrow(() -> {
            interactionEventService.recordInteraction(minimalRequest);
        });

        // Assert
        verify(kafkaTemplate).send(eq("behavioral-events"), eq("1"), any());
    }
}