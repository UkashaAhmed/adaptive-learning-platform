package com.adaptivelearning.progress.service;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.Subject;
import com.adaptivelearning.models.enums.DifficultyLevel;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.progress.dto.*;
import com.adaptivelearning.progress.repository.ChildProfileRepository;
import com.adaptivelearning.progress.repository.LearningSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for classroom management and educational system integration
 */
@Service
public class ClassroomIntegrationService {
    
    @Autowired
    private ChildProfileRepository childProfileRepository;
    
    @Autowired
    private LearningSessionRepository learningSessionRepository;
    
    @Autowired
    private BehavioralAnalysisService behavioralAnalysisService;
    
    /**
     * Creates a classroom group
     */
    public ClassroomGroup createClassroomGroup(String groupName, String teacherEmail, String teacherName, String gradeLevel) {
        ClassroomGroup group = new ClassroomGroup(null, groupName, teacherEmail);
        group.setTeacherName(teacherName);
        group.setGradeLevel(gradeLevel);
        group.setStudentIds(new ArrayList<>());
        
        // In a real implementation, this would be persisted to database
        // For now, we'll simulate with a generated ID
        group.setId(System.currentTimeMillis());
        
        return group;
    }
    
    /**
     * Adds students to a classroom group
     */
    public ClassroomGroup addStudentsToGroup(Long groupId, List<Long> studentIds) {
        // In a real implementation, this would fetch from database
        ClassroomGroup group = new ClassroomGroup(groupId, "Sample Group", "teacher@example.com");
        
        // Validate that all students exist and are accessible to the teacher
        List<ChildProfile> students = childProfileRepository.findAllById(studentIds);
        if (students.size() != studentIds.size()) {
            throw new IllegalArgumentException("Some student IDs are invalid or inaccessible");
        }
        
        group.setStudentIds(studentIds);
        return group;
    }
    
    /**
     * Generates lesson plan suggestions based on student profiles
     */
    public LessonPlan generateLessonPlan(List<Long> studentIds, Subject subject, String gradeLevel, List<String> learningObjectives) {
        List<ChildProfile> students = childProfileRepository.findAllById(studentIds);
        
        LessonPlan lessonPlan = new LessonPlan("Adaptive " + subject.name() + " Lesson", subject, gradeLevel);
        lessonPlan.setLearningObjectives(learningObjectives);
        
        // Analyze student profiles to determine adaptations needed
        Map<Neurodivergence, Long> neurodivergenceCount = students.stream()
            .flatMap(s -> s.getNeurodivergences().stream())
            .collect(Collectors.groupingBy(n -> n, Collectors.counting()));
        
        // Get recent performance data for all students
        List<LearningSession> recentSessions = new ArrayList<>();
        for (ChildProfile student : students) {
            List<LearningSession> studentSessions = learningSessionRepository
                .findByChildIdAndSubjectAndCompletedTrue(student.getId(), subject)
                .stream()
                .limit(5)
                .collect(Collectors.toList());
            recentSessions.addAll(studentSessions);
        }
        
        // Determine base difficulty level
        OptionalDouble avgAccuracy = recentSessions.stream()
            .filter(s -> s.getAccuracyPercentage() != null)
            .mapToDouble(LearningSession::getAccuracyPercentage)
            .average();
        
        DifficultyLevel baseDifficulty = determineDifficultyFromAccuracy(avgAccuracy.orElse(75.0));
        lessonPlan.setBaseDifficulty(baseDifficulty);
        
        // Generate activity recommendations
        List<ActivityRecommendation> activities = generateActivityRecommendations(
            subject, baseDifficulty, neurodivergenceCount, learningObjectives);
        lessonPlan.setRecommendedActivities(activities);
        
        // Create adaptation strategies
        Map<String, Object> adaptationStrategies = generateAdaptationStrategies(neurodivergenceCount, students);
        lessonPlan.setAdaptationStrategies(adaptationStrategies);
        
        // Set curriculum alignment
        lessonPlan.setCurriculumStandard("Common Core"); // Default, could be configurable
        
        // Estimate duration based on activities
        int totalDuration = activities.stream()
            .mapToInt(a -> a.getEstimatedDurationMinutes() != null ? a.getEstimatedDurationMinutes() : 15)
            .sum();
        lessonPlan.setEstimatedDurationMinutes(totalDuration);
        
        // Set required materials
        lessonPlan.setRequiredMaterials(generateRequiredMaterials(subject, activities));
        
        // Set assessment criteria
        lessonPlan.setAssessmentCriteria(generateAssessmentCriteria(learningObjectives));
        
        return lessonPlan;
    }
    
    /**
     * Gets curriculum alignment information for a subject and grade level
     */
    public List<CurriculumAlignment> getCurriculumAlignment(Subject subject, String gradeLevel, String curriculumStandard) {
        List<CurriculumAlignment> alignments = new ArrayList<>();
        
        // Generate sample curriculum alignments based on subject and grade
        switch (subject) {
            case MATH -> alignments.add(createMathAlignment(gradeLevel, curriculumStandard));
            case READING -> alignments.add(createReadingAlignment(gradeLevel, curriculumStandard));
            case SCIENCE -> alignments.add(createScienceAlignment(gradeLevel, curriculumStandard));
            case SOCIAL_SKILLS -> alignments.add(createSocialSkillsAlignment(gradeLevel, curriculumStandard));
            default -> alignments.add(createGeneralAlignment(subject, gradeLevel, curriculumStandard));
        }
        
        return alignments;
    }
    
    /**
     * Gets available educational system integrations
     */
    public List<EducationalSystemIntegration> getAvailableIntegrations() {
        List<EducationalSystemIntegration> integrations = new ArrayList<>();
        
        // Google Classroom integration
        EducationalSystemIntegration googleClassroom = new EducationalSystemIntegration("Google Classroom", "LMS");
        googleClassroom.setSupportedFeatures(Map.of(
            "roster_sync", true,
            "assignment_sync", true,
            "grade_passback", true,
            "progress_sharing", true
        ));
        integrations.add(googleClassroom);
        
        // Canvas integration
        EducationalSystemIntegration canvas = new EducationalSystemIntegration("Canvas", "LMS");
        canvas.setSupportedFeatures(Map.of(
            "roster_sync", true,
            "assignment_sync", true,
            "grade_passback", true,
            "progress_sharing", true,
            "outcome_alignment", true
        ));
        integrations.add(canvas);
        
        // PowerSchool integration
        EducationalSystemIntegration powerSchool = new EducationalSystemIntegration("PowerSchool", "SIS");
        powerSchool.setSupportedFeatures(Map.of(
            "student_info_sync", true,
            "grade_passback", true,
            "attendance_sync", false,
            "iep_sync", true
        ));
        integrations.add(powerSchool);
        
        // Schoology integration
        EducationalSystemIntegration schoology = new EducationalSystemIntegration("Schoology", "LMS");
        schoology.setSupportedFeatures(Map.of(
            "roster_sync", true,
            "assignment_sync", true,
            "grade_passback", true,
            "analytics_sync", true
        ));
        integrations.add(schoology);
        
        return integrations;
    }
    
    /**
     * Configures an educational system integration
     */
    public EducationalSystemIntegration configureIntegration(String systemName, Map<String, String> config) {
        EducationalSystemIntegration integration = getAvailableIntegrations().stream()
            .filter(i -> i.getSystemName().equals(systemName))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Integration not found: " + systemName));
        
        integration.setApiEndpoint(config.get("apiEndpoint"));
        integration.setAuthenticationConfig(config);
        integration.setActive(true);
        integration.setSyncStatus("CONFIGURED");
        integration.setLastSync(LocalDateTime.now());
        
        return integration;
    }
    
    /**
     * Gets group activity recommendations for classroom scenarios
     */
    public List<ActivityRecommendation> getGroupActivityRecommendations(List<Long> studentIds, Subject subject) {
        List<ChildProfile> students = childProfileRepository.findAllById(studentIds);
        
        // Analyze group composition
        Map<Neurodivergence, Long> neurodivergenceCount = students.stream()
            .flatMap(s -> s.getNeurodivergences().stream())
            .collect(Collectors.groupingBy(n -> n, Collectors.counting()));
        
        List<ActivityRecommendation> recommendations = new ArrayList<>();
        
        // Collaborative activities that work well for mixed neurodivergent groups
        ActivityRecommendation peerTutoring = new ActivityRecommendation(
            "peer-tutoring-" + subject.name().toLowerCase(),
            "Peer Tutoring Activity",
            "Students work in pairs to teach each other concepts, promoting social interaction and reinforcing learning"
        );
        peerTutoring.setActivityType("collaborative");
        peerTutoring.setEstimatedDurationMinutes(20);
        peerTutoring.setOptimizedFor(Arrays.asList(Neurodivergence.AUTISM, Neurodivergence.ADHD));
        peerTutoring.setConfidenceScore(0.85);
        peerTutoring.setRationale("Peer tutoring helps autistic students practice social skills while allowing ADHD students to move and engage actively");
        recommendations.add(peerTutoring);
        
        // Structured group work
        ActivityRecommendation structuredGroup = new ActivityRecommendation(
            "structured-group-" + subject.name().toLowerCase(),
            "Structured Group Investigation",
            "Small groups investigate different aspects of a topic with clear roles and timelines"
        );
        structuredGroup.setActivityType("investigation");
        structuredGroup.setEstimatedDurationMinutes(30);
        structuredGroup.setOptimizedFor(Arrays.asList(Neurodivergence.ADHD, Neurodivergence.DYSLEXIA));
        structuredGroup.setConfidenceScore(0.80);
        structuredGroup.setRationale("Clear structure and defined roles help ADHD students stay focused while visual supports assist dyslexic learners");
        recommendations.add(structuredGroup);
        
        // Multi-sensory stations
        ActivityRecommendation multiSensory = new ActivityRecommendation(
            "multisensory-stations-" + subject.name().toLowerCase(),
            "Multi-Sensory Learning Stations",
            "Students rotate through stations with different sensory approaches to the same concept"
        );
        multiSensory.setActivityType("stations");
        multiSensory.setEstimatedDurationMinutes(25);
        multiSensory.setOptimizedFor(Arrays.asList(Neurodivergence.AUTISM, Neurodivergence.DYSLEXIA, Neurodivergence.ADHD));
        multiSensory.setConfidenceScore(0.90);
        multiSensory.setRationale("Multiple sensory approaches accommodate different processing styles and provide movement opportunities");
        recommendations.add(multiSensory);
        
        return recommendations;
    }
    
    // Helper methods
    private DifficultyLevel determineDifficultyFromAccuracy(double accuracy) {
        if (accuracy >= 90) return DifficultyLevel.HARD;
        else if (accuracy >= 80) return DifficultyLevel.NORMAL;
        else if (accuracy >= 70) return DifficultyLevel.EASY;
        else return DifficultyLevel.VERY_EASY;
    }
    
    private List<ActivityRecommendation> generateActivityRecommendations(
            Subject subject, DifficultyLevel difficulty, Map<Neurodivergence, Long> neurodivergenceCount, List<String> objectives) {
        
        List<ActivityRecommendation> activities = new ArrayList<>();
        
        // Generate subject-specific activities
        switch (subject) {
            case MATH -> activities.add(createMathActivity(difficulty, neurodivergenceCount));
            case READING -> activities.add(createReadingActivity(difficulty, neurodivergenceCount));
            case SCIENCE -> activities.add(createScienceActivity(difficulty, neurodivergenceCount));
            default -> activities.add(createGeneralActivity(subject, difficulty, neurodivergenceCount));
        }
        
        return activities;
    }
    
    private Map<String, Object> generateAdaptationStrategies(Map<Neurodivergence, Long> neurodivergenceCount, List<ChildProfile> students) {
        Map<String, Object> strategies = new HashMap<>();
        
        if (neurodivergenceCount.containsKey(Neurodivergence.ADHD)) {
            strategies.put("adhd_adaptations", Arrays.asList(
                "Provide movement breaks every 10-15 minutes",
                "Use timers and visual schedules",
                "Offer fidget tools during instruction",
                "Break tasks into smaller chunks"
            ));
        }
        
        if (neurodivergenceCount.containsKey(Neurodivergence.AUTISM)) {
            strategies.put("autism_adaptations", Arrays.asList(
                "Provide clear structure and routines",
                "Use visual supports and social stories",
                "Allow processing time for transitions",
                "Offer sensory breaks as needed"
            ));
        }
        
        if (neurodivergenceCount.containsKey(Neurodivergence.DYSLEXIA)) {
            strategies.put("dyslexia_adaptations", Arrays.asList(
                "Use multi-sensory reading approaches",
                "Provide text-to-speech options",
                "Allow extra time for reading tasks",
                "Use graphic organizers for writing"
            ));
        }
        
        // General strategies for mixed groups
        strategies.put("universal_design", Arrays.asList(
            "Provide multiple means of representation",
            "Offer choice in how students demonstrate learning",
            "Use clear, consistent instructions",
            "Provide immediate feedback"
        ));
        
        return strategies;
    }
    
    private List<String> generateRequiredMaterials(Subject subject, List<ActivityRecommendation> activities) {
        List<String> materials = new ArrayList<>();
        materials.add("Tablets or computers with adaptive learning platform access");
        materials.add("Noise-canceling headphones");
        materials.add("Visual timer");
        materials.add("Fidget tools");
        
        switch (subject) {
            case MATH -> materials.addAll(Arrays.asList("Manipulatives", "Calculator", "Graph paper"));
            case READING -> materials.addAll(Arrays.asList("Books at various reading levels", "Highlighters", "Graphic organizers"));
            case SCIENCE -> materials.addAll(Arrays.asList("Lab materials", "Safety equipment", "Observation journals"));
            default -> {
                // No additional materials for other subjects
            }
        }
        
        return materials;
    }
    
    private Map<String, String> generateAssessmentCriteria(List<String> objectives) {
        Map<String, String> criteria = new HashMap<>();
        
        for (int i = 0; i < objectives.size(); i++) {
            String objective = objectives.get(i);
            criteria.put("objective_" + (i + 1), "Student demonstrates understanding of: " + objective);
        }
        
        criteria.put("engagement", "Student actively participates in learning activities");
        criteria.put("collaboration", "Student works effectively with peers when appropriate");
        criteria.put("self_regulation", "Student uses provided supports and strategies effectively");
        
        return criteria;
    }
    
    // Curriculum alignment helper methods
    private CurriculumAlignment createMathAlignment(String gradeLevel, String standard) {
        CurriculumAlignment alignment = new CurriculumAlignment(standard, "MATH." + gradeLevel + ".NBT", gradeLevel);
        alignment.setStandardDescription("Number and Operations in Base Ten");
        alignment.setAlignedObjectives(Arrays.asList(
            "Understand place value concepts",
            "Perform multi-digit arithmetic",
            "Solve word problems involving operations"
        ));
        alignment.setAlignmentScore(0.92);
        return alignment;
    }
    
    private CurriculumAlignment createReadingAlignment(String gradeLevel, String standard) {
        CurriculumAlignment alignment = new CurriculumAlignment(standard, "ELA." + gradeLevel + ".RL", gradeLevel);
        alignment.setStandardDescription("Reading Literature");
        alignment.setAlignedObjectives(Arrays.asList(
            "Determine central message or lesson",
            "Describe characters and their actions",
            "Use illustrations to demonstrate understanding"
        ));
        alignment.setAlignmentScore(0.88);
        return alignment;
    }
    
    private CurriculumAlignment createScienceAlignment(String gradeLevel, String standard) {
        CurriculumAlignment alignment = new CurriculumAlignment(standard, "SCI." + gradeLevel + ".PS", gradeLevel);
        alignment.setStandardDescription("Physical Science");
        alignment.setAlignedObjectives(Arrays.asList(
            "Observe and describe properties of materials",
            "Investigate cause and effect relationships",
            "Make predictions based on observations"
        ));
        alignment.setAlignmentScore(0.85);
        return alignment;
    }
    
    private CurriculumAlignment createSocialSkillsAlignment(String gradeLevel, String standard) {
        CurriculumAlignment alignment = new CurriculumAlignment(standard, "SS." + gradeLevel + ".SOC", gradeLevel);
        alignment.setStandardDescription("Social Skills Development");
        alignment.setAlignedObjectives(Arrays.asList(
            "Practice appropriate social interactions",
            "Develop communication skills",
            "Learn cooperation and teamwork"
        ));
        alignment.setAlignmentScore(0.80);
        return alignment;
    }
    
    private CurriculumAlignment createGeneralAlignment(Subject subject, String gradeLevel, String standard) {
        CurriculumAlignment alignment = new CurriculumAlignment(standard, subject.name() + "." + gradeLevel, gradeLevel);
        alignment.setStandardDescription("General " + subject.name() + " Standards");
        alignment.setAlignedObjectives(Arrays.asList(
            "Demonstrate subject-specific knowledge",
            "Apply learning to new situations",
            "Communicate understanding effectively"
        ));
        alignment.setAlignmentScore(0.75);
        return alignment;
    }
    
    // Activity creation helper methods
    private ActivityRecommendation createMathActivity(DifficultyLevel difficulty, Map<Neurodivergence, Long> neurodivergenceCount) {
        ActivityRecommendation activity = new ActivityRecommendation(
            "adaptive-math-" + difficulty.name().toLowerCase(),
            "Adaptive Math Problem Solving",
            "Interactive math problems that adjust difficulty based on student responses"
        );
        activity.setDifficulty(difficulty);
        activity.setEstimatedDurationMinutes(20);
        activity.setActivityType("problem_solving");
        activity.setOptimizedFor(new ArrayList<>(neurodivergenceCount.keySet()));
        activity.setConfidenceScore(0.88);
        return activity;
    }
    
    private ActivityRecommendation createReadingActivity(DifficultyLevel difficulty, Map<Neurodivergence, Long> neurodivergenceCount) {
        ActivityRecommendation activity = new ActivityRecommendation(
            "adaptive-reading-" + difficulty.name().toLowerCase(),
            "Interactive Reading Comprehension",
            "Reading passages with comprehension questions and vocabulary support"
        );
        activity.setDifficulty(difficulty);
        activity.setEstimatedDurationMinutes(25);
        activity.setActivityType("reading_comprehension");
        activity.setOptimizedFor(new ArrayList<>(neurodivergenceCount.keySet()));
        activity.setConfidenceScore(0.85);
        return activity;
    }
    
    private ActivityRecommendation createScienceActivity(DifficultyLevel difficulty, Map<Neurodivergence, Long> neurodivergenceCount) {
        ActivityRecommendation activity = new ActivityRecommendation(
            "adaptive-science-" + difficulty.name().toLowerCase(),
            "Virtual Science Investigation",
            "Interactive science experiments and observations with guided inquiry"
        );
        activity.setDifficulty(difficulty);
        activity.setEstimatedDurationMinutes(30);
        activity.setActivityType("investigation");
        activity.setOptimizedFor(new ArrayList<>(neurodivergenceCount.keySet()));
        activity.setConfidenceScore(0.82);
        return activity;
    }
    
    private ActivityRecommendation createGeneralActivity(Subject subject, DifficultyLevel difficulty, Map<Neurodivergence, Long> neurodivergenceCount) {
        ActivityRecommendation activity = new ActivityRecommendation(
            "adaptive-" + subject.name().toLowerCase() + "-" + difficulty.name().toLowerCase(),
            "Adaptive " + subject.name() + " Activity",
            "Interactive " + subject.name().toLowerCase() + " activity with personalized adaptations"
        );
        activity.setDifficulty(difficulty);
        activity.setEstimatedDurationMinutes(20);
        activity.setActivityType("interactive");
        activity.setOptimizedFor(new ArrayList<>(neurodivergenceCount.keySet()));
        activity.setConfidenceScore(0.80);
        return activity;
    }
}