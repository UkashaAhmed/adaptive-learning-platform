package com.adaptivelearning.gateway;

import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
@CrossOrigin(origins = "*")
public class TestController {

    @GetMapping("/recommendations/{childId}")
    public Mono<Map<String, Object>> getRecommendations(@PathVariable Long childId) {
        Map<String, Object> response = new HashMap<>();
        response.put("childId", childId);
        response.put("suggestedDifficulty", "NORMAL");
        response.put("recommendedSessionDurationMinutes", 15);
        response.put("breakRecommended", false);
        response.put("confidenceScore", 0.85);
        response.put("reasoningExplanation", "Mock recommendations for testing CORS");
        return Mono.just(response);
    }

    @GetMapping("/modules/{childId}")
    public Mono<Map<String, Object>[]> getModules(@PathVariable Long childId) {
        Map<String, Object> module1 = new HashMap<>();
        module1.put("id", "mock-1");
        module1.put("title", "Welcome Activity");
        module1.put("description", "A welcoming interactive activity to get started");
        module1.put("subject", "SOCIAL_SKILLS");
        module1.put("baseDifficulty", "EASY");
        
        return Mono.just(new Map[]{module1});
    }
}