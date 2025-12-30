package com.adaptivelearning.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.HashMap;

@SpringBootApplication
@RestController
@CrossOrigin(origins = "http://localhost:3000")
public class SimpleAuthService {

    public static void main(String[] args) {
        SpringApplication.run(SimpleAuthService.class, args);
    }

    @PostMapping("/api/auth/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("token", "mock-jwt-token-" + System.currentTimeMillis());
        response.put("email", request.get("email"));
        response.put("firstName", request.get("firstName"));
        response.put("lastName", request.get("lastName"));
        response.put("role", request.get("role"));
        response.put("userId", 1L);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/auth/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("token", "mock-jwt-token-" + System.currentTimeMillis());
        response.put("email", request.get("email"));
        response.put("firstName", "Test");
        response.put("lastName", "User");
        response.put("role", "PARENT");
        response.put("userId", 1L);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api/users/children")
    public ResponseEntity<Object[]> getChildren() {
        Map<String, Object> child1 = new HashMap<>();
        child1.put("id", 1L);
        child1.put("firstName", "Emma");
        child1.put("lastName", "Johnson");
        child1.put("age", 8);
        child1.put("neurodivergences", new String[]{"ADHD"});
        
        Map<String, Object> child2 = new HashMap<>();
        child2.put("id", 2L);
        child2.put("firstName", "Alex");
        child2.put("lastName", "Smith");
        child2.put("age", 10);
        child2.put("neurodivergences", new String[]{"AUTISM"});
        
        return ResponseEntity.ok(new Object[]{child1, child2});
    }

    @PostMapping("/api/users/children")
    public ResponseEntity<Map<String, Object>> createChild(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>(request);
        response.put("id", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}