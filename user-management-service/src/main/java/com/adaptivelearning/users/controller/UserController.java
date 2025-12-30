package com.adaptivelearning.users.controller;

import com.adaptivelearning.models.entity.ChildProfile;
import com.adaptivelearning.models.entity.SensoryProfile;
import com.adaptivelearning.users.dto.CreateChildProfileRequest;
import com.adaptivelearning.users.dto.SensoryProfileUpdateRequest;
import com.adaptivelearning.users.dto.UpdateChildProfileRequest;
import com.adaptivelearning.users.service.SensoryProfileService;
import com.adaptivelearning.users.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for user management operations
 * Implements child profile CRUD operations with role-based access control
 */
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private final UserService userService;
    private final SensoryProfileService sensoryProfileService;
    
    @Autowired
    public UserController(UserService userService, SensoryProfileService sensoryProfileService) {
        this.userService = userService;
        this.sensoryProfileService = sensoryProfileService;
    }
    
    /**
     * Create a new child profile
     * Accessible by parents, teachers, and admins
     */
    @PostMapping("/children")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ChildProfile> createChildProfile(
            @Valid @RequestBody CreateChildProfileRequest request,
            Authentication authentication) {
        
        ChildProfile childProfile = userService.createChildProfile(request, authentication);
        return new ResponseEntity<>(childProfile, HttpStatus.CREATED);
    }
    
    /**
     * Get all child profiles accessible to the current user
     */
    @GetMapping("/children")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<List<ChildProfile>> getChildProfiles(Authentication authentication) {
        List<ChildProfile> profiles = userService.getChildProfiles(authentication);
        return ResponseEntity.ok(profiles);
    }
    
    /**
     * Get a specific child profile by ID
     */
    @GetMapping("/children/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ChildProfile> getChildProfile(
            @PathVariable Long id,
            Authentication authentication) {
        
        ChildProfile childProfile = userService.getChildProfile(id, authentication);
        return ResponseEntity.ok(childProfile);
    }
    
    /**
     * Update a child profile
     */
    @PutMapping("/children/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<ChildProfile> updateChildProfile(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChildProfileRequest request,
            Authentication authentication) {
        
        ChildProfile updatedProfile = userService.updateChildProfile(id, request, authentication);
        return ResponseEntity.ok(updatedProfile);
    }
    
    /**
     * Delete a child profile (soft delete)
     * Only parents and admins can delete profiles
     */
    @DeleteMapping("/children/{id}")
    @PreAuthorize("hasAnyRole('PARENT', 'ADMIN')")
    public ResponseEntity<Void> deleteChildProfile(
            @PathVariable Long id,
            Authentication authentication) {
        
        userService.deleteChildProfile(id, authentication);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Get child profiles by age range
     * Admin and teacher access only
     */
    @GetMapping("/children/age-range")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public ResponseEntity<List<ChildProfile>> getChildProfilesByAgeRange(
            @RequestParam Integer minAge,
            @RequestParam Integer maxAge,
            Authentication authentication) {
        
        List<ChildProfile> profiles = userService.getChildProfilesByAgeRange(minAge, maxAge, authentication);
        return ResponseEntity.ok(profiles);
    }
    
    // Sensory Profile Management Endpoints
    
    /**
     * Get sensory profile for a child
     */
    @GetMapping("/children/{id}/sensory-profile")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<SensoryProfile> getSensoryProfile(
            @PathVariable Long id,
            Authentication authentication) {
        
        // Validate access to the child profile first
        userService.getChildProfile(id, authentication);
        
        SensoryProfile sensoryProfile = sensoryProfileService.getSensoryProfile(id);
        return ResponseEntity.ok(sensoryProfile);
    }
    
    /**
     * Update sensory profile settings
     * Supports real-time adjustments for sensory control panel
     */
    @PutMapping("/children/{id}/sensory-profile")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<SensoryProfile> updateSensoryProfile(
            @PathVariable Long id,
            @Valid @RequestBody SensoryProfileUpdateRequest request,
            Authentication authentication) {
        
        // Validate access to the child profile first
        userService.getChildProfile(id, authentication);
        
        SensoryProfile updatedProfile = sensoryProfileService.updateSensoryProfile(id, request);
        return ResponseEntity.ok(updatedProfile);
    }
    
    /**
     * Apply emergency sensory reduction settings
     * Used when sensory overload is detected
     */
    @PostMapping("/children/{id}/sensory-profile/emergency-reduction")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<SensoryProfile> applyEmergencySensoryReduction(
            @PathVariable Long id,
            Authentication authentication) {
        
        // Validate access to the child profile first
        userService.getChildProfile(id, authentication);
        
        SensoryProfile updatedProfile = sensoryProfileService.applyEmergencySensoryReduction(id);
        return ResponseEntity.ok(updatedProfile);
    }
    
    /**
     * Reset sensory profile to default settings
     */
    @PostMapping("/children/{id}/sensory-profile/reset")
    @PreAuthorize("hasAnyRole('PARENT', 'TEACHER', 'ADMIN')")
    public ResponseEntity<SensoryProfile> resetSensoryProfile(
            @PathVariable Long id,
            Authentication authentication) {
        
        // Validate access to the child profile first
        userService.getChildProfile(id, authentication);
        
        SensoryProfile resetProfile = sensoryProfileService.resetToDefaults(id);
        return ResponseEntity.ok(resetProfile);
    }
}