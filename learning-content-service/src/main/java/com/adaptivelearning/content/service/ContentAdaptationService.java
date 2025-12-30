package com.adaptivelearning.content.service;

import com.adaptivelearning.content.dto.ContentRecommendation;
import com.adaptivelearning.models.document.LearningModule;
import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.enums.DifficultyLevel;
import com.adaptivelearning.models.enums.Neurodivergence;
import com.adaptivelearning.models.enums.Subject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for adapting learning content based on child profiles and behavioral patterns
 */
@Service
public class ContentAdaptationService {

    private static final Logger logger = LoggerFactory.getLogger(ContentAdaptationService.class);

    private final RestTemplate restTemplate;
    private final List<LearningModule> mockModules;

    public ContentAdaptationService() {
        this.restTemplate = new RestTemplate();
        this.mockModules = createMockModules();
    }

    /**
     * Create mock learning modules for testing
     */
    private List<LearningModule> createMockModules() {
        List<LearningModule> modules = new ArrayList<>();
        
        LearningModule module1 = new LearningModule();
        module1.setId("mock-1");
        module1.setTitle("Welcome Activity");
        module1.setDescription("A welcoming interactive activity to get started");
        module1.setSubject(Subject.SOCIAL_SKILLS);
        module1.setBaseDifficulty(DifficultyLevel.EASY);
        module1.setIsActive(true);
        module1.setIsPublished(true);
        
        LearningModule module2 = new LearningModule();
        module2.setId("mock-2");
        module2.setTitle("Math Fun");
        module2.setDescription("Basic math activities with colorful visuals");
        module2.setSubject(Subject.MATH);
        module2.setBaseDifficulty(DifficultyLevel.NORMAL);
        module2.setIsActive(true);
        module2.setIsPublished(true);
        
        LearningModule module3 = new LearningModule();
        module3.setId("mock-3");
        module3.setTitle("Reading Adventure");
        module3.setDescription("Interactive reading exercises");
        module3.setSubject(Subject.READING);
        module3.setBaseDifficulty(DifficultyLevel.EASY);
        module3.setIsActive(true);
        module3.setIsPublished(true);
        
        modules.add(module1);
        modules.add(module2);
        modules.add(module3);
        
        return modules;
    }

    /**
     * Get adapted learning content for a specific child
     */
    public List<LearningModule> getAdaptedContentForChild(Long childId) {
        logger.debug("Getting adapted content for child: {}", childId);
        
        try {
            // Get child profile from user management service
            ChildProfile childProfile = getChildProfile(childId);
            
            // Filter and adapt modules based on child profile
            List<LearningModule> adaptedModules = mockModules.stream()
                .filter(module -> isModuleSuitableForChild(module, childProfile))
                .map(module -> adaptModuleForChild(module, childProfile))
                .collect(Collectors.toList());
            
            // Sort by relevance (neurodivergence optimization, age appropriateness)
            adaptedModules.sort((m1, m2) -> calculateRelevanceScore(m2, childProfile) - calculateRelevanceScore(m1, childProfile));
            
            logger.debug("Found {} adapted modules for child {}", adaptedModules.size(), childId);
            return adaptedModules;
            
        } catch (Exception e) {
            logger.error("Error getting adapted content for child {}: {}", childId, e.getMessage());
            // Fallback to basic modules
            return mockModules.stream()
                .limit(5)
                .collect(Collectors.toList());
        }
    }

    /**
     * Get a specific adapted module for a child
     */
    public LearningModule getAdaptedModule(String moduleId, Long childId) {
        logger.debug("Getting adapted module {} for child {}", moduleId, childId);
        
        Optional<LearningModule> moduleOpt = mockModules.stream()
            .filter(m -> m.getId().equals(moduleId))
            .findFirst();
            
        if (moduleOpt.isEmpty()) {
            throw new RuntimeException("Learning module not found: " + moduleId);
        }
        
        try {
            ChildProfile childProfile = getChildProfile(childId);
            return adaptModuleForChild(moduleOpt.get(), childProfile);
        } catch (Exception e) {
            logger.error("Error adapting module {} for child {}: {}", moduleId, childId, e.getMessage());
            return moduleOpt.get(); // Return original module as fallback
        }
    }

    /**
     * Get content recommendations for a child
     */
    public ContentRecommendation getContentRecommendations(Long childId) {
        logger.debug("Getting content recommendations for child: {}", childId);
        
        try {
            ChildProfile childProfile = getChildProfile(childId);
            
            // Get recent behavioral patterns (would integrate with AI service)
            Map<String, Object> behavioralInsights = getBehavioralInsights(childId);
            
            // Generate recommendations
            ContentRecommendation recommendation = new ContentRecommendation();
            recommendation.setChildId(childId);
            
            // Get recommended modules
            List<LearningModule> recommendedModules = getRecommendedModulesForChild(childProfile, behavioralInsights);
            recommendation.setRecommendedModules(recommendedModules);
            
            // Set difficulty suggestion
            recommendation.setSuggestedDifficulty(calculateOptimalDifficulty(childProfile, behavioralInsights));
            
            // Set adaptation suggestions
            recommendation.setAdaptationSuggestions(generateAdaptationSuggestions(childProfile, behavioralInsights));
            
            // Set session recommendations
            recommendation.setRecommendedSessionDurationMinutes(calculateOptimalSessionDuration(childProfile, behavioralInsights));
            recommendation.setBreakRecommended(shouldRecommendBreak(behavioralInsights));
            
            recommendation.setConfidenceScore(0.85); // Would be calculated based on data quality
            recommendation.setReasoningExplanation(generateReasoningExplanation(childProfile, behavioralInsights));
            
            return recommendation;
            
        } catch (Exception e) {
            logger.error("Error generating recommendations for child {}: {}", childId, e.getMessage());
            // Return basic recommendation
            ContentRecommendation fallback = new ContentRecommendation();
            fallback.setChildId(childId);
            fallback.setRecommendedModules(mockModules.stream().limit(3).collect(Collectors.toList()));
            fallback.setSuggestedDifficulty(DifficultyLevel.NORMAL);
            fallback.setRecommendedSessionDurationMinutes(15);
            return fallback;
        }
    }

    /**
     * Get all available modules
     */
    public List<LearningModule> getAllModules() {
        return mockModules.stream()
            .filter(m -> m.getIsActive() && m.getIsPublished())
            .collect(Collectors.toList());
    }

    /**
     * Get filtered modules
     */
    public List<LearningModule> getFilteredModules(String subject, Integer minAge, Integer maxAge) {
        return mockModules.stream()
            .filter(m -> m.getIsActive() && m.getIsPublished())
            .filter(m -> subject == null || m.getSubject().toString().equalsIgnoreCase(subject))
            .collect(Collectors.toList());
    }

    // Private helper methods

    private ChildProfile getChildProfile(Long childId) {
        try {
            // Call user management service to get child profile
            String url = "http://localhost:8081/api/users/children/" + childId;
            return restTemplate.getForObject(url, ChildProfile.class);
        } catch (Exception e) {
            logger.warn("Could not fetch child profile for {}: {}", childId, e.getMessage());
            // Return minimal profile for fallback
            ChildProfile fallback = new ChildProfile();
            fallback.setId(childId);
            fallback.setAge(8); // Default age
            return fallback;
        }
    }

    private boolean isModuleSuitableForChild(LearningModule module, ChildProfile childProfile) {
        // For now, all modules are suitable
        return true;
    }

    private LearningModule adaptModuleForChild(LearningModule module, ChildProfile childProfile) {
        // For now, return the module as-is
        return module;
    }

    private int calculateRelevanceScore(LearningModule module, ChildProfile childProfile) {
        // Simple scoring based on subject preference
        return 1;
    }

    private Map<String, Object> getBehavioralInsights(Long childId) {
        // Placeholder for behavioral insights from AI service
        Map<String, Object> insights = new HashMap<>();
        insights.put("attentionSpan", 15); // minutes
        insights.put("frustrationLevel", "low");
        insights.put("preferredDifficulty", "normal");
        insights.put("recentSuccessRate", 0.75);
        return insights;
    }

    private List<LearningModule> getRecommendedModulesForChild(ChildProfile childProfile, Map<String, Object> behavioralInsights) {
        return mockModules.stream()
            .limit(3) // Limit to top 3 recommendations
            .collect(Collectors.toList());
    }

    private DifficultyLevel calculateOptimalDifficulty(ChildProfile childProfile, Map<String, Object> behavioralInsights) {
        // Calculate optimal difficulty based on recent performance and behavioral patterns
        Double successRate = (Double) behavioralInsights.get("recentSuccessRate");
        if (successRate == null) return DifficultyLevel.NORMAL;
        
        if (successRate > 0.8) {
            return DifficultyLevel.HARD;
        } else if (successRate > 0.6) {
            return DifficultyLevel.NORMAL;
        } else {
            return DifficultyLevel.EASY;
        }
    }

    private Map<String, Object> generateAdaptationSuggestions(ChildProfile childProfile, Map<String, Object> behavioralInsights) {
        Map<String, Object> suggestions = new HashMap<>();
        
        // Sensory adaptations
        if (childProfile.getSensoryProfile() != null) {
            suggestions.put("reduceVisualStimulation", childProfile.getSensoryProfile().getVisualSensitivity().toString().contains("HIGH"));
            suggestions.put("reduceAudioStimulation", childProfile.getSensoryProfile().getSoundSensitivity().toString().contains("HIGH"));
        }
        
        // Behavioral adaptations
        String frustrationLevel = (String) behavioralInsights.get("frustrationLevel");
        if ("high".equals(frustrationLevel)) {
            suggestions.put("simplifyTasks", true);
            suggestions.put("increaseRewardFrequency", true);
        }
        
        return suggestions;
    }

    private Integer calculateOptimalSessionDuration(ChildProfile childProfile, Map<String, Object> behavioralInsights) {
        Integer attentionSpan = (Integer) behavioralInsights.get("attentionSpan");
        if (attentionSpan != null) {
            return Math.min(attentionSpan, 30); // Cap at 30 minutes
        }
        
        // Default based on age
        int age = childProfile.getAge();
        if (age <= 6) return 10;
        if (age <= 10) return 15;
        return 20;
    }

    private Boolean shouldRecommendBreak(Map<String, Object> behavioralInsights) {
        String frustrationLevel = (String) behavioralInsights.get("frustrationLevel");
        return "high".equals(frustrationLevel) || "medium".equals(frustrationLevel);
    }

    private String generateReasoningExplanation(ChildProfile childProfile, Map<String, Object> behavioralInsights) {
        StringBuilder explanation = new StringBuilder();
        explanation.append("Recommendations based on: ");
        
        if (childProfile.getNeurodivergences() != null && !childProfile.getNeurodivergences().isEmpty()) {
            explanation.append("neurodivergence profile (")
                .append(childProfile.getNeurodivergences().stream()
                    .map(Enum::toString)
                    .collect(Collectors.joining(", ")))
                .append("), ");
        }
        
        explanation.append("age (").append(childProfile.getAge()).append(" years), ");
        
        Double successRate = (Double) behavioralInsights.get("recentSuccessRate");
        if (successRate != null) {
            explanation.append("recent success rate (").append(Math.round(successRate * 100)).append("%)");
        }
        
        return explanation.toString();
    }
}