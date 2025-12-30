package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.BehavioralEventType;
import com.adaptivelearning.progress.dto.AttentionPattern;
import com.adaptivelearning.progress.dto.BehavioralAnalysis;
import com.adaptivelearning.progress.repository.BehavioralEventRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for analyzing behavioral patterns and detecting learning trends
 */
@Service
public class BehavioralAnalysisService {
    
    @Autowired
    private BehavioralEventRepository behavioralEventRepository;
    
    @Autowired
    private LearningSessionRepository learningSessionRepository;
    
    /**
     * Analyzes behavioral patterns for a child over a specified period
     */
    public BehavioralAnalysis analyzeBehavioralPatterns(Long childId, LocalDateTime startDate, LocalDateTime endDate) {
        BehavioralAnalysis analysis = new BehavioralAnalysis(childId);
        
        // Get behavioral events for the period
        List<BehavioralEvent> events = behavioralEventRepository.findByChildIdAndDateRange(childId, startDate, endDate);
        List<LearningSession> sessions = learningSessionRepository.findByChildIdAndDateRange(childId, startDate, endDate);
        
        // Analyze event frequency
        analysis.setEventFrequency(calculateEventFrequency(events));
        
        // Identify patterns
        analysis.setIdentifiedPatterns(identifyBehavioralPatterns(events, sessions));
        
        // Generate recommendations
        analysis.setRecommendations(generateRecommendations(events, sessions));
        
        // Calculate trends
        analysis.setOverallEngagementTrend(calculateEngagementTrend(sessions));
        analysis.setAttentionSpanTrend(calculateAttentionSpanTrend(sessions));
        analysis.setFrustrationLevel(calculateFrustrationLevel(events));
        
        // Identify triggers and success factors
        analysis.setTriggerEvents(identifyTriggerEvents(events));
        analysis.setSuccessFactors(identifySuccessFactors(events, sessions));
        
        // Analyze adaptation effectiveness
        analysis.setAdaptationEffectiveness(analyzeAdaptationEffectiveness(events));
        
        return analysis;
    }
    
    /**
     * Detects attention patterns and optimal learning times
     */
    public List<AttentionPattern> detectAttentionPatterns(Long childId, LocalDateTime startDate, LocalDateTime endDate) {
        List<LearningSession> sessions = learningSessionRepository.findByChildIdAndDateRange(childId, startDate, endDate);
        
        // Group sessions by time of day
        Map<String, List<LearningSession>> sessionsByTimeOfDay = sessions.stream()
            .collect(Collectors.groupingBy(this::categorizeTimeOfDay));
        
        List<AttentionPattern> patterns = new ArrayList<>();
        
        for (Map.Entry<String, List<LearningSession>> entry : sessionsByTimeOfDay.entrySet()) {
            String timeOfDay = entry.getKey();
            List<LearningSession> timeSessions = entry.getValue();
            
            if (!timeSessions.isEmpty()) {
                AttentionPattern pattern = new AttentionPattern();
                pattern.setTimeOfDay(timeOfDay);
                pattern.setSessionCount(timeSessions.size());
                
                // Calculate average focus duration
                OptionalDouble avgDuration = timeSessions.stream()
                    .filter(s -> s.getDurationMinutes() != null)
                    .mapToInt(LearningSession::getDurationMinutes)
                    .average();
                
                if (avgDuration.isPresent()) {
                    pattern.setAverageFocusDurationMinutes((int) avgDuration.getAsDouble());
                }
                
                // Calculate average focus score
                OptionalDouble avgFocusScore = timeSessions.stream()
                    .filter(s -> s.getFocusScore() != null)
                    .mapToDouble(LearningSession::getFocusScore)
                    .average();
                
                if (avgFocusScore.isPresent()) {
                    pattern.setFocusScore(avgFocusScore.getAsDouble());
                }
                
                // Determine optimal time range
                LocalTime earliestStart = timeSessions.stream()
                    .map(s -> s.getStartTime().toLocalTime())
                    .min(LocalTime::compareTo)
                    .orElse(LocalTime.MIDNIGHT);
                
                LocalTime latestEnd = timeSessions.stream()
                    .filter(s -> s.getEndTime() != null)
                    .map(s -> s.getEndTime().toLocalTime())
                    .max(LocalTime::compareTo)
                    .orElse(LocalTime.MIDNIGHT);
                
                pattern.setOptimalStartTime(earliestStart);
                pattern.setOptimalEndTime(latestEnd);
                
                patterns.add(pattern);
            }
        }
        
        return patterns.stream()
            .sorted((p1, p2) -> Double.compare(p2.getFocusScore() != null ? p2.getFocusScore() : 0.0, 
                                             p1.getFocusScore() != null ? p1.getFocusScore() : 0.0))
            .collect(Collectors.toList());
    }
    
    private Map<BehavioralEventType, Integer> calculateEventFrequency(List<BehavioralEvent> events) {
        return events.stream()
            .collect(Collectors.groupingBy(
                BehavioralEvent::getEventType,
                Collectors.collectingAndThen(Collectors.counting(), Math::toIntExact)
            ));
    }
    
    private List<String> identifyBehavioralPatterns(List<BehavioralEvent> events, List<LearningSession> sessions) {
        List<String> patterns = new ArrayList<>();
        
        // Pattern: High distraction events
        long distractionEvents = events.stream()
            .filter(e -> e.getEventType() == BehavioralEventType.DISTRACTION_DETECTED || 
                        e.getEventType() == BehavioralEventType.PAUSE)
            .count();
        
        if (distractionEvents > events.size() * 0.3) {
            patterns.add("High frequency of distraction events detected");
        }
        
        // Pattern: Consistent engagement
        long engagementEvents = events.stream()
            .filter(e -> e.getEventType() == BehavioralEventType.FOCUS_SUSTAINED)
            .count();
        
        if (engagementEvents > events.size() * 0.4) {
            patterns.add("Strong engagement pattern observed");
        }
        
        // Pattern: Adaptation effectiveness
        long adaptationEvents = events.stream()
            .filter(BehavioralEvent::getAdaptationTriggered)
            .count();
        
        if (adaptationEvents > 0) {
            patterns.add("Behavioral adaptations are being triggered regularly");
        }
        
        return patterns;
    }
    
    private List<String> generateRecommendations(List<BehavioralEvent> events, List<LearningSession> sessions) {
        List<String> recommendations = new ArrayList<>();
        
        // Analyze session duration patterns
        OptionalDouble avgDuration = sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .average();
        
        if (avgDuration.isPresent() && avgDuration.getAsDouble() < 15) {
            recommendations.add("Consider shorter learning sessions with more frequent breaks");
        }
        
        // Analyze accuracy patterns
        OptionalDouble avgAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        if (avgAccuracy.isPresent() && avgAccuracy.getAsDouble() < 70) {
            recommendations.add("Content difficulty may need adjustment - consider easier tasks");
        }
        
        // Analyze frustration events
        long frustrationEvents = events.stream()
            .filter(e -> e.getEventType() == BehavioralEventType.FRUSTRATION_DETECTED)
            .count();
        
        if (frustrationEvents > events.size() * 0.2) {
            recommendations.add("High frustration detected - implement more positive reinforcement");
        }
        
        return recommendations;
    }
    
    private Double calculateEngagementTrend(List<LearningSession> sessions) {
        if (sessions.size() < 2) return 0.0;
        
        List<LearningSession> sortedSessions = sessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .sorted(Comparator.comparing(LearningSession::getStartTime))
            .collect(Collectors.toList());
        
        if (sortedSessions.size() < 2) return 0.0;
        
        // Simple trend calculation: compare first half to second half
        int midPoint = sortedSessions.size() / 2;
        double firstHalfAvg = sortedSessions.subList(0, midPoint).stream()
            .mapToDouble(LearningSession::getEngagementScore)
            .average().orElse(0.0);
        
        double secondHalfAvg = sortedSessions.subList(midPoint, sortedSessions.size()).stream()
            .mapToDouble(LearningSession::getEngagementScore)
            .average().orElse(0.0);
        
        return secondHalfAvg - firstHalfAvg;
    }
    
    private Double calculateAttentionSpanTrend(List<LearningSession> sessions) {
        if (sessions.size() < 2) return 0.0;
        
        List<LearningSession> sortedSessions = sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .sorted(Comparator.comparing(LearningSession::getStartTime))
            .collect(Collectors.toList());
        
        if (sortedSessions.size() < 2) return 0.0;
        
        // Simple trend calculation: compare first half to second half
        int midPoint = sortedSessions.size() / 2;
        double firstHalfAvg = sortedSessions.subList(0, midPoint).stream()
            .mapToInt(LearningSession::getDurationMinutes)
            .average().orElse(0.0);
        
        double secondHalfAvg = sortedSessions.subList(midPoint, sortedSessions.size()).stream()
            .mapToInt(LearningSession::getDurationMinutes)
            .average().orElse(0.0);
        
        return secondHalfAvg - firstHalfAvg;
    }
    
    private Double calculateFrustrationLevel(List<BehavioralEvent> events) {
        if (events.isEmpty()) return 0.0;
        
        long frustrationEvents = events.stream()
            .filter(e -> e.getEventType() == BehavioralEventType.FRUSTRATION_DETECTED)
            .count();
        
        return (double) frustrationEvents / events.size() * 100.0;
    }
    
    private List<String> identifyTriggerEvents(List<BehavioralEvent> events) {
        List<String> triggers = new ArrayList<>();
        
        Map<BehavioralEventType, Long> eventCounts = events.stream()
            .collect(Collectors.groupingBy(BehavioralEvent::getEventType, Collectors.counting()));
        
        // Identify high-frequency negative events as triggers
        if (eventCounts.getOrDefault(BehavioralEventType.DISTRACTION_DETECTED, 0L) > events.size() * 0.2) {
            triggers.add("Frequent distractions");
        }
        
        if (eventCounts.getOrDefault(BehavioralEventType.FRUSTRATION_DETECTED, 0L) > events.size() * 0.1) {
            triggers.add("Task difficulty causing frustration");
        }
        
        if (eventCounts.getOrDefault(BehavioralEventType.PAUSE, 0L) > events.size() * 0.15) {
            triggers.add("Extended pauses indicating attention loss");
        }
        
        return triggers;
    }
    
    private List<String> identifySuccessFactors(List<BehavioralEvent> events, List<LearningSession> sessions) {
        List<String> successFactors = new ArrayList<>();
        
        // High engagement sessions
        long highEngagementSessions = sessions.stream()
            .filter(s -> s.getEngagementScore() != null && s.getEngagementScore() > 80.0)
            .count();
        
        if (highEngagementSessions > sessions.size() * 0.3) {
            successFactors.add("Strong engagement in interactive activities");
        }
        
        // High accuracy sessions
        long highAccuracySessions = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null && s.getAccuracyPercentage() > 85.0)
            .count();
        
        if (highAccuracySessions > sessions.size() * 0.3) {
            successFactors.add("Consistent high accuracy performance");
        }
        
        // Successful adaptations
        long successfulAdaptations = events.stream()
            .filter(e -> e.getAdaptationTriggered() && e.getEventType() == BehavioralEventType.FOCUS_SUSTAINED)
            .count();
        
        if (successfulAdaptations > 0) {
            successFactors.add("Positive response to behavioral adaptations");
        }
        
        return successFactors;
    }
    
    private Map<String, Double> analyzeAdaptationEffectiveness(List<BehavioralEvent> events) {
        Map<String, Double> effectiveness = new HashMap<>();
        
        // Group events by adaptation type
        Map<String, List<BehavioralEvent>> adaptationGroups = events.stream()
            .filter(e -> e.getAdaptationTriggered() && e.getAdaptationType() != null)
            .collect(Collectors.groupingBy(BehavioralEvent::getAdaptationType));
        
        for (Map.Entry<String, List<BehavioralEvent>> entry : adaptationGroups.entrySet()) {
            String adaptationType = entry.getKey();
            List<BehavioralEvent> adaptationEvents = entry.getValue();
            
            // Calculate effectiveness as percentage of positive outcomes
            long positiveOutcomes = adaptationEvents.stream()
                .filter(e -> e.getEventType() == BehavioralEventType.FOCUS_SUSTAINED || 
                           e.getEventType() == BehavioralEventType.SUCCESS_CELEBRATION)
                .count();
            
            double effectivenessScore = adaptationEvents.isEmpty() ? 0.0 : 
                (double) positiveOutcomes / adaptationEvents.size() * 100.0;
            
            effectiveness.put(adaptationType, effectivenessScore);
        }
        
        return effectiveness;
    }
    
    private String categorizeTimeOfDay(LearningSession session) {
        int hour = session.getStartTime().getHour();
        
        if (hour >= 6 && hour < 12) {
            return "MORNING";
        } else if (hour >= 12 && hour < 18) {
            return "AFTERNOON";
        } else {
            return "EVENING";
        }
    }
}