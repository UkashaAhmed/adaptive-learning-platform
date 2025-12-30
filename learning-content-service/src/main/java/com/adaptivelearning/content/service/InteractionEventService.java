package com.adaptivelearning.content.service;

import com.adaptivelearning.content.dto.InteractionEventRequest;
import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service for recording and processing user interaction events
 */
@Service
public class InteractionEventService {

    private static final Logger logger = LoggerFactory.getLogger(InteractionEventService.class);
    private static final String BEHAVIORAL_EVENTS_TOPIC = "behavioral-events";

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Autowired
    public InteractionEventService(KafkaTemplate<String, Object> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.restTemplate = new RestTemplate();
    }

    /**
     * Record an interaction event from the frontend
     */
    public void recordInteraction(InteractionEventRequest request) {
        logger.debug("Recording interaction event for child {} of type {}", 
            request.getChildId(), request.getEventType());

        try {
            // Create behavioral event
            BehavioralEvent behavioralEvent = createBehavioralEvent(request);
            
            // Send to Kafka for real-time processing
            sendToKafka(behavioralEvent);
            
            // Store in database (via user management service)
            storeBehavioralEvent(behavioralEvent);
            
            // Trigger adaptation analysis if needed
            if (shouldTriggerAdaptation(request)) {
                triggerAdaptationAnalysis(request);
            }
            
            logger.debug("Successfully recorded interaction event for child {}", request.getChildId());
            
        } catch (Exception e) {
            logger.error("Error recording interaction event for child {}: {}", 
                request.getChildId(), e.getMessage(), e);
            // Don't throw exception to avoid disrupting user experience
        }
    }

    /**
     * Process behavioral event for real-time adaptation
     */
    public void processBehavioralEvent(BehavioralEvent event) {
        logger.debug("Processing behavioral event {} for child {}", 
            event.getEventType(), event.getChild().getId());

        try {
            // Analyze behavioral patterns
            analyzeBehavioralPatterns(event);
            
            // Update child's behavioral profile
            updateBehavioralProfile(event);
            
            // Generate adaptation recommendations if needed
            if (event.getAdaptationTriggered()) {
                generateAdaptationRecommendations(event);
            }
            
        } catch (Exception e) {
            logger.error("Error processing behavioral event for child {}: {}", 
                event.getChild().getId(), e.getMessage(), e);
        }
    }

    // Private helper methods

    private BehavioralEvent createBehavioralEvent(InteractionEventRequest request) {
        BehavioralEvent event = new BehavioralEvent();
        
        // Set basic properties
        event.setEventType(request.getEventType());
        event.setTimestamp(request.getTimestamp());
        event.setSessionId(request.getSessionId());
        event.setLearningModuleId(request.getLearningModuleId());
        event.setActivityId(request.getActivityId());
        event.setDurationMs(request.getDurationMs());
        event.setResponseTimeMs(request.getResponseTimeMs());
        event.setAccuracy(request.getAccuracy());
        
        // Convert interaction data to JSON
        if (request.getInteractionData() != null) {
            try {
                event.setInteractionData(objectMapper.writeValueAsString(request.getInteractionData()));
            } catch (JsonProcessingException e) {
                logger.warn("Could not serialize interaction data: {}", e.getMessage());
            }
        }
        
        // Convert context data to JSON
        if (request.getContextData() != null) {
            try {
                event.setContextData(objectMapper.writeValueAsString(request.getContextData()));
            } catch (JsonProcessingException e) {
                logger.warn("Could not serialize context data: {}", e.getMessage());
            }
        }
        
        // Set child profile (would normally fetch from database)
        ChildProfile childProfile = new ChildProfile();
        childProfile.setId(request.getChildId());
        event.setChild(childProfile);
        
        return event;
    }

    private void sendToKafka(BehavioralEvent event) {
        try {
            kafkaTemplate.send(BEHAVIORAL_EVENTS_TOPIC, event.getChild().getId().toString(), event);
            logger.debug("Sent behavioral event to Kafka topic: {}", BEHAVIORAL_EVENTS_TOPIC);
        } catch (Exception e) {
            logger.error("Failed to send behavioral event to Kafka: {}", e.getMessage());
        }
    }

    private void storeBehavioralEvent(BehavioralEvent event) {
        try {
            // Call user management service to store the behavioral event
            String url = "http://localhost:8081/api/users/behavioral-events";
            restTemplate.postForObject(url, event, Void.class);
            logger.debug("Stored behavioral event in database");
        } catch (Exception e) {
            logger.warn("Could not store behavioral event in database: {}", e.getMessage());
        }
    }

    private boolean shouldTriggerAdaptation(InteractionEventRequest request) {
        // Determine if this interaction should trigger adaptation analysis
        switch (request.getEventType()) {
            case DISTRACTION_DETECTED:
            case FRUSTRATION_DETECTED:
            case SENSORY_OVERLOAD:
            case RAPID_TAPPING:
                return true;
            case INCORRECT_ANSWER:
                // Trigger adaptation if accuracy is very low
                return request.getAccuracy() != null && request.getAccuracy() < 0.3;
            case TIMEOUT:
                // Trigger adaptation if response time is very long
                return request.getResponseTimeMs() != null && request.getResponseTimeMs() > 30000; // 30 seconds
            default:
                return false;
        }
    }

    private void triggerAdaptationAnalysis(InteractionEventRequest request) {
        try {
            // Call AI service for immediate adaptation analysis
            String url = "http://localhost:8083/api/ai/analyze-adaptation";
            restTemplate.postForObject(url, request, Void.class);
            logger.debug("Triggered adaptation analysis for child {}", request.getChildId());
        } catch (Exception e) {
            logger.warn("Could not trigger adaptation analysis: {}", e.getMessage());
        }
    }

    private void analyzeBehavioralPatterns(BehavioralEvent event) {
        // Analyze patterns in behavioral events
        // This would involve looking at recent events for the child and identifying patterns
        
        // For now, just log the analysis
        logger.debug("Analyzing behavioral patterns for event type: {}", event.getEventType());
        
        // Set adaptation triggered flag based on event type
        switch (event.getEventType()) {
            case DISTRACTION_DETECTED:
            case FRUSTRATION_DETECTED:
            case SENSORY_OVERLOAD:
                event.setAdaptationTriggered(true);
                event.setAdaptationType("difficulty_reduction");
                break;
            case FOCUS_SUSTAINED:
            case SUCCESS_CELEBRATION:
                event.setAdaptationTriggered(true);
                event.setAdaptationType("difficulty_increase");
                break;
            default:
                event.setAdaptationTriggered(false);
        }
    }

    private void updateBehavioralProfile(BehavioralEvent event) {
        // Update the child's behavioral profile based on this event
        // This would involve calling the user management service to update behavioral metrics
        
        try {
            String url = "http://localhost:8081/api/users/children/" + event.getChild().getId() + "/behavioral-profile";
            restTemplate.postForObject(url, event, Void.class);
            logger.debug("Updated behavioral profile for child {}", event.getChild().getId());
        } catch (Exception e) {
            logger.warn("Could not update behavioral profile: {}", e.getMessage());
        }
    }

    private void generateAdaptationRecommendations(BehavioralEvent event) {
        // Generate specific adaptation recommendations based on the behavioral event
        
        logger.debug("Generating adaptation recommendations for child {} based on event type: {}", 
            event.getChild().getId(), event.getEventType());
        
        try {
            // Call AI service to generate recommendations
            String url = "http://localhost:8083/api/ai/generate-recommendations";
            restTemplate.postForObject(url, event, Void.class);
            logger.debug("Generated adaptation recommendations for child {}", event.getChild().getId());
        } catch (Exception e) {
            logger.warn("Could not generate adaptation recommendations: {}", e.getMessage());
        }
    }
}