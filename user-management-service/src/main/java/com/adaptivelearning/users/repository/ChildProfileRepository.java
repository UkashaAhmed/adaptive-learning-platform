package com.adaptivelearning.users.repository;

import com.adaptivelearning.models.entity.ChildProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for ChildProfile entity operations
 */
@Repository
public interface ChildProfileRepository extends JpaRepository<ChildProfile, Long> {
    
    /**
     * Find all active child profiles
     */
    List<ChildProfile> findByActiveTrue();
    
    /**
     * Find child profiles by parent email
     */
    List<ChildProfile> findByParentEmailAndActiveTrue(String parentEmail);
    
    /**
     * Find child profiles by teacher email
     */
    List<ChildProfile> findByTeacherEmailAndActiveTrue(String teacherEmail);
    
    /**
     * Find child profile by ID and ensure it's active
     */
    Optional<ChildProfile> findByIdAndActiveTrue(Long id);
    
    /**
     * Check if a child profile exists for a given parent email
     */
    boolean existsByParentEmailAndActiveTrue(String parentEmail);
    
    /**
     * Find child profiles with sensory profile loaded
     */
    @Query("SELECT c FROM ChildProfile c LEFT JOIN FETCH c.sensoryProfile WHERE c.id = :id AND c.active = true")
    Optional<ChildProfile> findByIdWithSensoryProfile(@Param("id") Long id);
    
    /**
     * Find child profiles by age range
     */
    List<ChildProfile> findByAgeBetweenAndActiveTrue(Integer minAge, Integer maxAge);
    
    /**
     * Find inactive profiles older than the specified date
     */
    @Query("SELECT cp FROM ChildProfile cp WHERE cp.active = false AND cp.updatedAt < :cutoffDate")
    List<ChildProfile> findInactiveProfilesOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}