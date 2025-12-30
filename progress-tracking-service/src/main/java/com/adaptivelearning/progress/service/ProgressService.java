package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.progress.dto.*;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for aggregating progress data and generating dashboard information
 */
@Service
public class ProgressService {
    
    @Autowired
    private ChildProfileRepository childProfileRepository;
    
    @Autowired
    private LearningSessionRepository learningSessionRepository;
    
    @Autowired
    private BehavioralAnalysisService behavioralAnalysisService;
    
    /**
     * Generates comprehensive progress dashboard for a child
     */
    public ProgressDashboard generateProgressDashboard(Long childId) {
        Optional<ChildProfile> childOpt = childProfileRepository.findByIdAndActiveTrue(childId);
        if (childOpt.isEmpty()) {
            throw new IllegalArgumentException("Child profile not found: " + childId);
        }
        
        ChildProfile child = childOpt.get();
        String childName = child.getFirstName() + (child.getLastName() != null ? " " + child.getLastName() : "");
        
        ProgressDashboard dashboard = new ProgressDashboard(childId, childName);
        
        // Get all completed sessions
        List<LearningSession> completedSessions = learningSessionRepository.findByChildIdAndCompletedTrueOrderByStartTimeDesc(childId);
        
        // Calculate basic metrics
        dashboard.setTotalSessionsCompleted(completedSessions.size());
        
        Integer totalTimeSpent = completedSessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .sum();
        dashboard.setTotalTimeSpentMinutes(totalTimeSpent);
        
        // Calculate average scores
        OptionalDouble avgAccuracy = completedSessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        if (avgAccuracy.isPresent()) {
            dashboard.setOverallAccuracyPercentage(avgAccuracy.getAsDouble());
        }
        
        OptionalDouble avgFocus = completedSessions.stream()
            .filter(s -> s.getFocusScore() != null)
            .mapToDouble(LearningSession::getFocusScore)
            .average();
        if (avgFocus.isPresent()) {
            dashboard.setAverageFocusScore(avgFocus.getAsDouble());
        }
        
        OptionalDouble avgEngagement = completedSessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .mapToDouble(LearningSession::getEngagementScore)
            .average();
        if (avgEngagement.isPresent()) {
            dashboard.setAverageEngagementScore(avgEngagement.getAsDouble());
        }
        
        // Generate subject progress
        dashboard.setSubjectProgress(generateSubjectProgressMap(completedSessions));
        
        // Generate recent milestones
        dashboard.setRecentMilestones(generateRecentMilestones(completedSessions, child));
        
        // Get attention patterns
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);
        dashboard.setAttentionPatterns(behavioralAnalysisService.detectAttentionPatterns(childId, thirtyDaysAgo, LocalDateTime.now()));
        
        // Set last session date
        if (!completedSessions.isEmpty()) {
            dashboard.setLastSessionDate(completedSessions.get(0).getStartTime());
        }
        
        // Calculate streak days
        dashboard.setStreakDays(calculateStreakDays(completedSessions));
        
        // Generate skill development metrics
        dashboard.setSkillDevelopmentMetrics(generateSkillDevelopmentMetrics(completedSessions));
        
        return dashboard;
    }
    
    /**
     * Generates teacher dashboard with aggregated student data
     */
    public Map<String, Object> generateTeacherDashboard(String teacherEmail) {
        Map<String, Object> dashboard = new HashMap<>();
        
        List<ChildProfile> students = childProfileRepository.findByTeacherEmail(teacherEmail);
        dashboard.put("totalStudents", students.size());
        
        List<Map<String, Object>> studentSummaries = new ArrayList<>();
        
        for (ChildProfile student : students) {
            Map<String, Object> summary = new HashMap<>();
            summary.put("childId", student.getId());
            summary.put("childName", student.getFirstName() + (student.getLastName() != null ? " " + student.getLastName() : ""));
            summary.put("age", student.getAge());
            summary.put("neurodivergences", student.getNeurodivergences());
            
            // Get recent performance data
            List<LearningSession> recentSessions = learningSessionRepository.findByChildIdAndCompletedTrueOrderByStartTimeDesc(student.getId())
                .stream()
                .limit(10)
                .collect(Collectors.toList());
            
            if (!recentSessions.isEmpty()) {
                OptionalDouble avgAccuracy = recentSessions.stream()
                    .filter(s -> s.getAccuracyPercentage() != null)
                    .mapToDouble(LearningSession::getAccuracyPercentage)
                    .average();
                summary.put("recentAccuracy", avgAccuracy.orElse(0.0));
                
                summary.put("recentSessions", recentSessions.size());
                summary.put("lastSessionDate", recentSessions.get(0).getStartTime());
                
                // Calculate engagement trend
                OptionalDouble avgEngagement = recentSessions.stream()
                    .filter(s -> s.getEngagementScore() != null)
                    .mapToDouble(LearningSession::getEngagementScore)
                    .average();
                summary.put("engagementScore", avgEngagement.orElse(0.0));
            }
            
            studentSummaries.add(summary);
        }
        
        dashboard.put("students", studentSummaries);
        
        // Calculate class-wide metrics
        dashboard.put("classMetrics", calculateClassMetrics(students));
        
        return dashboard;
    }
    
    /**
     * Generates progress data for a specific time period
     */
    public Map<String, Object> generateProgressForPeriod(Long childId, LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> progress = new HashMap<>();
        
        List<LearningSession> sessions = learningSessionRepository.findByChildIdAndDateRange(childId, startDate, endDate);
        
        progress.put("periodStart", startDate);
        progress.put("periodEnd", endDate);
        progress.put("totalSessions", sessions.size());
        
        // Calculate period metrics
        progress.put("totalTimeMinutes", sessions.stream()
            .filter(s -> s.getDurationMinutes() != null)
            .mapToInt(LearningSession::getDurationMinutes)
            .sum());
        
        progress.put("averageAccuracy", sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average().orElse(0.0));
        
        progress.put("totalTasksCompleted", sessions.stream()
            .filter(s -> s.getTasksCompleted() != null)
            .mapToInt(LearningSession::getTasksCompleted)
            .sum());
        
        // Subject breakdown
        Map<Subject, List<LearningSession>> sessionsBySubject = sessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        Map<String, Object> subjectBreakdown = new HashMap<>();
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Map<String, Object> subjectData = new HashMap<>();
            List<LearningSession> subjectSessions = entry.getValue();
            
            subjectData.put("sessions", subjectSessions.size());
            subjectData.put("averageAccuracy", subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average().orElse(0.0));
            
            subjectBreakdown.put(entry.getKey().name(), subjectData);
        }
        progress.put("subjectBreakdown", subjectBreakdown);
        
        return progress;
    }
    
    private Map<Subject, SubjectProgress> generateSubjectProgressMap(List<LearningSession> sessions) {
        Map<Subject, SubjectProgress> subjectProgress = new HashMap<>();
        
        Map<Subject, List<LearningSession>> sessionsBySubject = sessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Subject subject = entry.getKey();
            List<LearningSession> subjectSessions = entry.getValue();
            
            SubjectProgress progress = new SubjectProgress(subject);
            progress.setSessionsCompleted(subjectSessions.size());
            
            // Calculate metrics
            progress.setTimeSpentMinutes(subjectSessions.stream()
                .filter(s -> s.getDurationMinutes() != null)
                .mapToInt(LearningSession::getDurationMinutes)
                .sum());
            
            OptionalDouble avgAccuracy = subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average();
            if (avgAccuracy.isPresent()) {
                progress.setAccuracyPercentage(avgAccuracy.getAsDouble());
            }
            
            progress.setTasksCompleted(subjectSessions.stream()
                .filter(s -> s.getTasksCompleted() != null)
                .mapToInt(LearningSession::getTasksCompleted)
                .sum());
            
            progress.setTotalTasks(subjectSessions.stream()
                .filter(s -> s.getTasksAttempted() != null)
                .mapToInt(LearningSession::getTasksAttempted)
                .sum());
            
            // Calculate improvement rate
            progress.setImprovementRate(calculateSubjectImprovementRate(subjectSessions));
            
            // Determine current level
            progress.setCurrentLevel(determineSubjectLevel(avgAccuracy.orElse(0.0)));
            
            subjectProgress.put(subject, progress);
        }
        
        return subjectProgress;
    }
    
    private List<LearningMilestone> generateRecentMilestones(List<LearningSession> sessions, ChildProfile child) {
        List<LearningMilestone> milestones = new ArrayList<>();
        
        // Analyze recent achievements
        List<LearningSession> recentSessions = sessions.stream()
            .limit(20)
            .collect(Collectors.toList());
        
        // High accuracy milestone
        long highAccuracySessions = recentSessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null && s.getAccuracyPercentage() >= 90.0)
            .count();
        
        if (highAccuracySessions >= 5) {
            milestones.add(new LearningMilestone(
                "High Accuracy Streak",
                "Achieved 90%+ accuracy in 5 consecutive sessions",
                null
            ));
        }
        
        // Engagement milestone
        long highEngagementSessions = recentSessions.stream()
            .filter(s -> s.getEngagementScore() != null && s.getEngagementScore() >= 85.0)
            .count();
        
        if (highEngagementSessions >= 3) {
            milestones.add(new LearningMilestone(
                "Sustained Engagement",
                "Maintained high engagement across multiple sessions",
                null
            ));
        }
        
        // Subject-specific milestones
        Map<Subject, List<LearningSession>> sessionsBySubject = recentSessions.stream()
            .filter(s -> s.getSubject() != null)
            .collect(Collectors.groupingBy(LearningSession::getSubject));
        
        for (Map.Entry<Subject, List<LearningSession>> entry : sessionsBySubject.entrySet()) {
            Subject subject = entry.getKey();
            List<LearningSession> subjectSessions = entry.getValue();
            
            OptionalDouble avgAccuracy = subjectSessions.stream()
                .filter(s -> s.getAccuracyPercentage() != null)
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average();
            
            if (avgAccuracy.isPresent() && avgAccuracy.getAsDouble() >= 85.0 && subjectSessions.size() >= 3) {
                milestones.add(new LearningMilestone(
                    subject.name() + " Mastery",
                    "Demonstrated mastery in " + subject.name().toLowerCase() + " activities",
                    subject
                ));
            }
        }
        
        // Sort by achieved date (most recent first)
        return milestones.stream()
            .sorted((m1, m2) -> m2.getAchievedDate().compareTo(m1.getAchievedDate()))
            .limit(5)
            .collect(Collectors.toList());
    }
    
    private Integer calculateStreakDays(List<LearningSession> sessions) {
        if (sessions.isEmpty()) return 0;
        
        // Sort sessions by date (most recent first)
        List<LearningSession> sortedSessions = sessions.stream()
            .sorted((s1, s2) -> s2.getStartTime().compareTo(s1.getStartTime()))
            .collect(Collectors.toList());
        
        Set<String> uniqueDays = new HashSet<>();
        LocalDateTime currentDate = LocalDateTime.now();
        int streak = 0;
        
        // Check consecutive days with sessions
        for (LearningSession session : sortedSessions) {
            String sessionDay = session.getStartTime().toLocalDate().toString();
            String currentDay = currentDate.toLocalDate().toString();
            
            if (sessionDay.equals(currentDay)) {
                if (!uniqueDays.contains(sessionDay)) {
                    uniqueDays.add(sessionDay);
                    streak++;
                }
                currentDate = currentDate.minusDays(1);
            } else {
                break;
            }
        }
        
        return streak;
    }
    
    private Map<String, Double> generateSkillDevelopmentMetrics(List<LearningSession> sessions) {
        Map<String, Double> metrics = new HashMap<>();
        
        // Problem-solving skill (based on accuracy improvement)
        List<LearningSession> sortedSessions = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .sorted(Comparator.comparing(LearningSession::getStartTime))
            .collect(Collectors.toList());
        
        if (sortedSessions.size() >= 10) {
            double earlyAccuracy = sortedSessions.subList(0, 5).stream()
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average().orElse(0.0);
            
            double recentAccuracy = sortedSessions.subList(sortedSessions.size() - 5, sortedSessions.size()).stream()
                .mapToDouble(LearningSession::getAccuracyPercentage)
                .average().orElse(0.0);
            
            metrics.put("problemSolving", Math.max(0.0, Math.min(100.0, recentAccuracy)));
        }
        
        // Focus and attention (based on session duration and focus scores)
        OptionalDouble avgFocusScore = sessions.stream()
            .filter(s -> s.getFocusScore() != null)
            .mapToDouble(LearningSession::getFocusScore)
            .average();
        
        if (avgFocusScore.isPresent()) {
            metrics.put("focusAndAttention", avgFocusScore.getAsDouble());
        }
        
        // Task persistence (based on completion rates)
        long completedTasks = sessions.stream()
            .filter(s -> s.getTasksCompleted() != null)
            .mapToLong(LearningSession::getTasksCompleted)
            .sum();
        
        long attemptedTasks = sessions.stream()
            .filter(s -> s.getTasksAttempted() != null)
            .mapToLong(LearningSession::getTasksAttempted)
            .sum();
        
        if (attemptedTasks > 0) {
            double persistenceScore = (double) completedTasks / attemptedTasks * 100.0;
            metrics.put("taskPersistence", persistenceScore);
        }
        
        // Learning adaptability (based on engagement with different subjects)
        Set<Subject> uniqueSubjects = sessions.stream()
            .map(LearningSession::getSubject)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet());
        
        double adaptabilityScore = Math.min(100.0, uniqueSubjects.size() * 25.0);
        metrics.put("learningAdaptability", adaptabilityScore);
        
        return metrics;
    }
    
    private Map<String, Object> calculateClassMetrics(List<ChildProfile> students) {
        Map<String, Object> metrics = new HashMap<>();
        
        List<LearningSession> allSessions = new ArrayList<>();
        for (ChildProfile student : students) {
            List<LearningSession> studentSessions = learningSessionRepository.findByChildIdAndCompletedTrueOrderByStartTimeDesc(student.getId());
            allSessions.addAll(studentSessions.stream().limit(10).collect(Collectors.toList()));
        }
        
        metrics.put("totalSessions", allSessions.size());
        
        OptionalDouble classAvgAccuracy = allSessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        metrics.put("classAverageAccuracy", classAvgAccuracy.orElse(0.0));
        
        OptionalDouble classAvgEngagement = allSessions.stream()
            .filter(s -> s.getEngagementScore() != null)
            .mapToDouble(LearningSession::getEngagementScore)
            .average();
        metrics.put("classAverageEngagement", classAvgEngagement.orElse(0.0));
        
        // Neurodivergence distribution
        Map<String, Long> neurodivergenceCount = students.stream()
            .flatMap(s -> s.getNeurodivergences().stream())
            .collect(Collectors.groupingBy(Enum::name, Collectors.counting()));
        metrics.put("neurodivergenceDistribution", neurodivergenceCount);
        
        return metrics;
    }
    
    private Double calculateSubjectImprovementRate(List<LearningSession> sessions) {
        if (sessions.size() < 2) return 0.0;
        
        List<LearningSession> sortedSessions = sessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .sorted(Comparator.comparing(LearningSession::getStartTime))
            .collect(Collectors.toList());
        
        if (sortedSessions.size() < 2) return 0.0;
        
        double firstAccuracy = sortedSessions.get(0).getAccuracyPercentage();
        double lastAccuracy = sortedSessions.get(sortedSessions.size() - 1).getAccuracyPercentage();
        
        return lastAccuracy - firstAccuracy;
    }
    
    private String determineSubjectLevel(double accuracy) {
        if (accuracy >= 90) return "Advanced";
        else if (accuracy >= 80) return "Proficient";
        else if (accuracy >= 70) return "Developing";
        else return "Beginning";
    }
}