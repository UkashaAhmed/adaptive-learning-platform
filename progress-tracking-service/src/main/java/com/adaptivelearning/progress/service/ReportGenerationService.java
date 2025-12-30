package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.progress.dto.IEPReport;
import com.adaptivelearning.progress.dto.SubjectProgress;
import com.adaptivelearning.progress.repository.BehavioralEventRepository;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for generating IEP-compatible reports and educational assessments
 */
@Service
public class ReportGenerationService {
    
    @Autowired
    private ChildProfileRepository childProfileRepository;
    
    @Autowired
    private LearningSessionRepository learningSessionRepository;
    
    @Autowired
    private BehavioralAnalysisService behavioralAnalysisService;
    
    @Autowired
    private BehavioralEventRepository behavioralEventRepository;
    
    /**
     * Generates an IEP-compatible progress report for a child
     */
    public IEPReport generateIEPReport(Long childId, LocalDateTime reportPeriodStart, LocalDateTime reportPeriodEnd) {
        Optional<ChildProfile> childOpt = childProfileRepository.findByIdAndActiveTrue(childId);
        if (childOpt.isEmpty()) {
            throw new IllegalArgumentException("Child profile not found: " + childId);
        }
        
        ChildProfile child = childOpt.get();
        String childName = child.getFirstName() + (child.getLastName() != null ? " " + child.getLastName() : "");
        
        IEPReport report = new IEPReport(childId, childName, reportPeriodStart, reportPeriodEnd);
        
        // Get learning sessions for the report period
        List<LearningSession> sessions = learningSessionRepository.findByChildIdAndDateRange(childId, reportPeriodStart, reportPeriodEnd);
        
        // Generate subject performance data
        report.setSubjectPerformance(generateSubjectPerformance(sessions));
        
        // Analyze goals and achievements
        report.setGoalsAchieved(identifyGoalsAchieved(sessions, child));
        report.setAreasForImprovement(identifyAreasForImprovement(sessions, child));
        
        // Document accommodations used
        report.setAccommodationsUsed(identifyAccommodationsUsed(child));
        
        // Generate behavioral observations
        report.setBehavioralObservations(generateBehavioralObservations(childId, reportPeriodStart, reportPeriodEnd));
        
        // Get behavioral events for the report period
        List<BehavioralEvent> behavioralEvents = behavioralEventRepository.findByChildIdAndDateRange(childId, reportPeriodStart, reportPeriodEnd);
        
        // Provide recommended strategies
        report.setRecommendedStrategies(generateRecommendedStrategies(sessions, child, behavioralEvents));
        
        // Generate assessment results
        report.setAssessmentResults(generateAssessmentResults(sessions));
        
        // Overall progress summary
        report.setOverallProgress(generateOverallProgressSummary(sessions, child));
        
        return report;
    }
    
    /**
     * Generates a curriculum-aligned assessment report
     */
    public Map<String, Object> generateCurriculumAlignedReport(Long childId, String curriculumStandard, LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> report = new HashMap<>();
        
        Optional<ChildProfile> childOpt = childProfileRepository.findByIdAndActiveTrue(childId);
        if (childOpt.isEmpty()) {
            throw new IllegalArgumentException("Child profile not found: " + childId);
        }
        
        ChildProfile child = childOpt.get();
        List<LearningSession> sessions = learningSessionRepository.findByChildIdAndDateRange(childId, startDate, endDate);
        
        report.put("childId", childId);
        report.put("childName", child.getFirstName() + (child.getLastName() != null ? " " + child.getLastName() : ""));
        report.put("curriculumStandard", curriculumStandard);
        report.put("reportPeriod", Map.of("start", startDate, "end", endDate));
        report.put("generatedDate", LocalDateTime.now());
        
        // Curriculum alignment analysis
        report.put("curriculumAlignment", analyzeCurriculumAlignment(sessions, curriculumStandard));
        
        // Performance metrics
        report.put("performanceMetrics", generatePerformanceMetrics(sessions));
        
        // Learning objectives progress
        report.put("learningObjectives", assessLearningObjectives(sessions, child));
        
        // Recommendations for curriculum support
        report.put("curriculumRecommendations", generateCurriculumRecommendations(sessions, child, curriculumStandard));
        
        return report;
    }
    
    private Map<Subject, SubjectProgress> generateSubjectPerformance(List<LearningSession> sessions) {
        Map<Subject, SubjectProgress> subjectPerformance = new HashMap<>();
        
        // Group sessions by subject
        Map<Subject, List<LearningSession>> sessionsBySubject = sessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Subject subject = entry.getKey();
            List<LearningSession> subjectSessions = entry.getValue();
            
            SubjectProgress progress = new SubjectProgress(subject);
            progress.setSessionsCompleted(subjectSessions.size());
            
            // Calculate total time spent
            int totalTime = subjectSessions.stream()
                .filter(s -> s.getDurationMinutes() != null)
                .mapToInt(LearningSession::getDurationMinutes)
                .sum();
            progress.setTimeSpentMinutes(totalTime);
            
            // Calculate average accuracy
            OptionalDouble avgAccuracy = subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average();
            if (avgAccuracy.isPresent()) {
                progress.setAccuracyPercentage(avgAccuracy.getAsDouble());
            }
            
            // Calculate improvement rate (simple trend)
            progress.setImprovementRate(calculateImprovementRate(subjectSessions));
            
            // Calculate tasks completed
            int tasksCompleted = subjectSessions.stream()
                .filter(s -> s.getTasksCompleted() != null)
                .mapToInt(LearningSession::getTasksCompleted)
                .sum();
            progress.setTasksCompleted(tasksCompleted);
            
            int totalTasks = subjectSessions.stream()
                .filter(s -> s.getTasksAttempted() != null)
                .mapToInt(LearningSession::getTasksAttempted)
                .sum();
            progress.setTotalTasks(totalTasks);
            
            // Determine current level based on performance
            progress.setCurrentLevel(determineCurrentLevel(avgAccuracy.orElse(0.0), tasksCompleted));
            
            subjectPerformance.put(subject, progress);
        }
        
        return subjectPerformance;
    }
    
    private List<String> identifyGoalsAchieved(List<LearningSession> sessions, ChildProfile child) {
        List<String> goalsAchieved = new ArrayList<>();
        
        // Analyze overall performance metrics
        OptionalDouble avgAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        if (avgAccuracy.isPresent() && avgAccuracy.getAsDouble() >= 80.0) {
            goalsAchieved.add("Maintained high accuracy performance (80%+ average)");
        }
        
        // Analyze engagement metrics
        OptionalDouble avgEngagement = sessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .mapToDouble(LearningSession::getEngagementScore)
            .average();
        
        if (avgEngagement.isPresent() && avgEngagement.getAsDouble() >= 75.0) {
            goalsAchieved.add("Demonstrated consistent engagement in learning activities");
        }
        
        // Analyze session completion
        long completedSessions = sessions.stream()
            .filter(LearningSession::getCompleted)
            .count();
        
        if (completedSessions >= sessions.size() * 0.9) {
            goalsAchieved.add("Excellent session completion rate (90%+)");
        }
        
        // Subject-specific achievements
        Map<Subject, List<LearningSession>> sessionsBySubject = sessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Subject subject = entry.getKey();
            List<LearningSession> subjectSessions = entry.getValue();
            
            OptionalDouble subjectAccuracy = subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average();
            
            if (subjectAccuracy.isPresent() && subjectAccuracy.getAsDouble() >= 85.0) {
                goalsAchieved.add("Mastery level performance in " + subject.name().toLowerCase());
            }
        }
        
        return goalsAchieved;
    }
    
    private List<String> identifyAreasForImprovement(List<LearningSession> sessions, ChildProfile child) {
        List<String> areasForImprovement = new ArrayList<>();
        
        // Analyze low-performing subjects
        Map<Subject, List<LearningSession>> sessionsBySubject = sessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Subject subject = entry.getKey();
            List<LearningSession> subjectSessions = entry.getValue();
            
            OptionalDouble subjectAccuracy = subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average();
            
            if (subjectAccuracy.isPresent() && subjectAccuracy.getAsDouble() < 70.0) {
                areasForImprovement.add("Needs additional support in " + subject.name().toLowerCase());
            }
        }
        
        // Analyze attention span
        OptionalDouble avgDuration = sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .average();
        
        if (avgDuration.isPresent() && avgDuration.getAsDouble() < 15.0) {
            areasForImprovement.add("Focus and attention span development");
        }
        
        // Analyze task completion
        OptionalDouble avgTaskCompletion = sessions.stream()
            .filter(s -> s.getTasksCompleted() != null && s.getTasksAttempted() != null && s.getTasksAttempted() > 0)
            .mapToDouble(s -> (double) s.getTasksCompleted() / s.getTasksAttempted())
            .average();
        
        if (avgTaskCompletion.isPresent() && avgTaskCompletion.getAsDouble() < 0.8) {
            areasForImprovement.add("Task completion and persistence skills");
        }
        
        return areasForImprovement;
    }
    
    private List<String> identifyAccommodationsUsed(ChildProfile child) {
        List<String> accommodations = new ArrayList<>();
        
        // Based on neurodivergences, identify likely accommodations
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.ADHD)) {
            accommodations.add("Shortened task segments with frequent breaks");
            accommodations.add("Visual progress indicators and timers");
            accommodations.add("Immediate feedback and positive reinforcement");
        }
        
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.AUTISM)) {
            accommodations.add("Predictable routine and clear expectations");
            accommodations.add("Sensory environment adjustments");
            accommodations.add("Visual supports and structured activities");
        }
        
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.DYSLEXIA)) {
            accommodations.add("Multi-sensory learning approaches");
            accommodations.add("Extended time for reading tasks");
            accommodations.add("Alternative text presentation formats");
        }
        
        // Sensory profile accommodations
        if (child.getSensoryProfile() != null) {
            accommodations.add("Customized sensory environment settings");
            accommodations.add("Adaptive visual and auditory presentation");
        }
        
        return accommodations;
    }
    
    private List<String> generateBehavioralObservations(Long childId, LocalDateTime startDate, LocalDateTime endDate) {
        List<String> observations = new ArrayList<>();
        
        try {
            var behavioralAnalysis = behavioralAnalysisService.analyzeBehavioralPatterns(childId, startDate, endDate);
            
            // Convert behavioral patterns to observations
            if (behavioralAnalysis.getIdentifiedPatterns() != null) {
                observations.addAll(behavioralAnalysis.getIdentifiedPatterns());
            }
            
            // Add engagement observations
            if (behavioralAnalysis.getOverallEngagementTrend() != null) {
                if (behavioralAnalysis.getOverallEngagementTrend() > 5.0) {
                    observations.add("Positive engagement trend observed over reporting period");
                } else if (behavioralAnalysis.getOverallEngagementTrend() < -5.0) {
                    observations.add("Declining engagement trend requires attention");
                }
            }
            
            // Add attention observations
            if (behavioralAnalysis.getAttentionSpanTrend() != null) {
                if (behavioralAnalysis.getAttentionSpanTrend() > 2.0) {
                    observations.add("Improving attention span and focus duration");
                } else if (behavioralAnalysis.getAttentionSpanTrend() < -2.0) {
                    observations.add("Attention span may need additional support");
                }
            }
            
        } catch (Exception e) {
            observations.add("Behavioral analysis data not available for this period");
        }
        
        return observations;
    }
    
    private List<String> generateRecommendedStrategies(List<LearningSession> sessions, ChildProfile child, List<BehavioralEvent> behavioralEvents) {
        List<String> strategies = new ArrayList<>();
        
        // Neurodivergence-specific strategies
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.ADHD)) {
            strategies.add("Implement movement breaks every 10-15 minutes");
            strategies.add("Use gamification and immediate rewards");
            strategies.add("Provide clear, step-by-step instructions");
        }
        
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.AUTISM)) {
            strategies.add("Maintain consistent routines and expectations");
            strategies.add("Use visual schedules and social stories");
            strategies.add("Provide advance notice of transitions");
        }
        
        // Performance-based strategies
        OptionalDouble avgAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        if (avgAccuracy.isPresent() && avgAccuracy.getAsDouble() < 75.0) {
            strategies.add("Reduce task complexity and provide more scaffolding");
            strategies.add("Increase positive reinforcement frequency");
        }
        
        // Behavioral adaptation-based strategies (Requirements 3.2)
        List<BehavioralEvent> adaptationEvents = behavioralEvents.stream()
            .filter(e -> e.getAdaptationTriggered() != null && e.getAdaptationTriggered())
            .collect(Collectors.toList());
        
        if (!adaptationEvents.isEmpty()) {
            // Always add a general strategy when adaptations occurred
            strategies.add("Continue monitoring behavioral patterns and applying adaptive interventions as needed");
            
            // Analyze adaptation types and generate corresponding strategies
            Set<String> adaptationTypes = adaptationEvents.stream()
                .map(BehavioralEvent::getAdaptationType)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
            
            for (String adaptationType : adaptationTypes) {
                switch (adaptationType.toLowerCase()) {
                    case "difficulty_adjustment":
                        strategies.add("Continue using adaptive difficulty adjustments based on real-time performance");
                        break;
                    case "sensory_modification":
                        strategies.add("Maintain sensory environment modifications that have been effective");
                        break;
                    case "break_suggestion":
                        strategies.add("Implement proactive break scheduling based on attention patterns");
                        break;
                    case "reward_increase":
                        strategies.add("Continue enhanced reward frequency during challenging tasks");
                        break;
                    default:
                        strategies.add("Continue " + adaptationType.replace("_", " ") + " adaptations as needed");
                        break;
                }
            }
            
            // Add general adaptation strategy if multiple adaptations occurred
            if (adaptationEvents.size() >= 5) {
                strategies.add("Monitor for patterns requiring frequent adaptations and adjust baseline settings");
            }
            
            // Analyze adaptation effectiveness patterns
            Map<String, Long> adaptationFrequency = adaptationEvents.stream()
                .filter(e -> e.getAdaptationType() != null)
                .collect(Collectors.groupingBy(BehavioralEvent::getAdaptationType, Collectors.counting()));
            
            // Suggest strategies based on most frequent adaptations
            adaptationFrequency.entrySet().stream()
                .filter(entry -> entry.getValue() >= 3)
                .forEach(entry -> {
                    String type = entry.getKey();
                    strategies.add("Consider proactive " + type.replace("_", " ") + " to prevent need for reactive adaptations");
                });
        }
        
        return strategies;
    }
    
    private Map<String, String> generateAssessmentResults(List<LearningSession> sessions) {
        Map<String, String> results = new HashMap<>();
        
        // Overall performance assessment
        OptionalDouble avgAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        if (avgAccuracy.isPresent()) {
            String performanceLevel;
            double accuracy = avgAccuracy.getAsDouble();
            if (accuracy >= 90) performanceLevel = "Excellent";
            else if (accuracy >= 80) performanceLevel = "Proficient";
            else if (accuracy >= 70) performanceLevel = "Developing";
            else performanceLevel = "Needs Support";
            
            results.put("Overall Performance", performanceLevel + " (" + String.format("%.1f", accuracy) + "% accuracy)");
        }
        
        // Engagement assessment
        OptionalDouble avgEngagement = sessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .mapToDouble(LearningSession::getEngagementScore)
            .average();
        
        if (avgEngagement.isPresent()) {
            String engagementLevel;
            double engagement = avgEngagement.getAsDouble();
            if (engagement >= 80) engagementLevel = "Highly Engaged";
            else if (engagement >= 60) engagementLevel = "Moderately Engaged";
            else engagementLevel = "Needs Engagement Support";
            
            results.put("Engagement Level", engagementLevel + " (" + String.format("%.1f", engagement) + " score)");
        }
        
        return results;
    }
    
    private String generateOverallProgressSummary(List<LearningSession> sessions, ChildProfile child) {
        StringBuilder summary = new StringBuilder();
        
        String childName = child.getFirstName();
        summary.append(childName).append(" has completed ").append(sessions.size()).append(" learning sessions during this reporting period. ");
        
        OptionalDouble avgAccuracy = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        if (avgAccuracy.isPresent()) {
            summary.append("Overall accuracy performance is ").append(String.format("%.1f", avgAccuracy.getAsDouble())).append("%. ");
        }
        
        long completedSessions = sessions.stream()
            .filter(LearningSession::getCompleted)
            .count();
        
        double completionRate = sessions.isEmpty() ? 0.0 : (double) completedSessions / sessions.size() * 100.0;
        summary.append("Session completion rate is ").append(String.format("%.1f", completionRate)).append("%. ");
        
        // Add neurodivergence-specific observations
        if (!child.getNeurodivergences().isEmpty()) {
            summary.append("Accommodations for ").append(child.getNeurodivergences().toString().toLowerCase())
                   .append(" have been implemented and are showing positive results.");
        }
        
        return summary.toString();
    }
    
    private Double calculateImprovementRate(List<LearningSession> sessions) {
        if (sessions.size() < 2) return 0.0;
        
        List<LearningSession> sortedSessions = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .sorted(Comparator.comparing(LearningSession::getStartTime))
            .collect(Collectors.toList());
        
        if (sortedSessions.size() < 2) return 0.0;
        
        // Simple linear trend calculation
        int midPoint = sortedSessions.size() / 2;
        double firstHalfAvg = sortedSessions.subList(0, midPoint).stream()
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average().orElse(0.0);
        
        double secondHalfAvg = sortedSessions.subList(midPoint, sortedSessions.size()).stream()
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average().orElse(0.0);
        
        return secondHalfAvg - firstHalfAvg;
    }
    
    private String determineCurrentLevel(double accuracy, int tasksCompleted) {
        if (accuracy >= 90 && tasksCompleted >= 50) return "Advanced";
        else if (accuracy >= 80 && tasksCompleted >= 30) return "Proficient";
        else if (accuracy >= 70 && tasksCompleted >= 20) return "Developing";
        else return "Beginning";
    }
    
    private Map<String, Object> analyzeCurriculumAlignment(List<LearningSession> sessions, String curriculumStandard) {
        Map<String, Object> alignment = new HashMap<>();
        
        // This would typically integrate with specific curriculum standards
        // For now, provide a general analysis
        alignment.put("standard", curriculumStandard);
        alignment.put("alignmentScore", 85.0); // Placeholder
        alignment.put("coveredObjectives", Arrays.asList("Mathematical reasoning", "Reading comprehension", "Problem solving"));
        alignment.put("missingObjectives", Arrays.asList("Advanced writing skills"));
        
        return alignment;
    }
    
    private Map<String, Object> generatePerformanceMetrics(List<LearningSession> sessions) {
        Map<String, Object> metrics = new HashMap<>();
        
        metrics.put("totalSessions", sessions.size());
        metrics.put("averageAccuracy", sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average().orElse(0.0));
        metrics.put("totalTimeMinutes", sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .sum());
        
        return metrics;
    }
    
    private List<String> assessLearningObjectives(List<LearningSession> sessions, ChildProfile child) {
        List<String> objectives = new ArrayList<>();
        
        // Based on age and performance, assess typical learning objectives
        if (child.getAge() >= 5 && child.getAge() <= 7) {
            objectives.add("Basic number recognition and counting - Achieved");
            objectives.add("Letter recognition and phonics - In Progress");
            objectives.add("Following multi-step instructions - Achieved");
        } else if (child.getAge() >= 8 && child.getAge() <= 10) {
            objectives.add("Basic arithmetic operations - Achieved");
            objectives.add("Reading comprehension - In Progress");
            objectives.add("Problem-solving strategies - Developing");
        } else if (child.getAge() >= 11 && child.getAge() <= 14) {
            objectives.add("Advanced mathematical concepts - In Progress");
            objectives.add("Critical thinking skills - Developing");
            objectives.add("Independent learning strategies - Achieved");
        }
        
        return objectives;
    }
    
    private List<String> generateCurriculumRecommendations(List<LearningSession> sessions, ChildProfile child, String curriculumStandard) {
        List<String> recommendations = new ArrayList<>();
        
        recommendations.add("Continue current adaptive learning approach");
        recommendations.add("Integrate more hands-on activities for kinesthetic learning");
        recommendations.add("Provide additional practice in identified weak areas");
        
        // Neurodivergence-specific curriculum recommendations
        if (child.getNeurodivergences().contains(com.adaptivelearning.models.enums.Neurodivergence.ADHD)) {
            recommendations.add("Incorporate movement-based learning activities");
            recommendations.add("Use shorter, more frequent assessment periods");
        }
        
        return recommendations;
    }
}