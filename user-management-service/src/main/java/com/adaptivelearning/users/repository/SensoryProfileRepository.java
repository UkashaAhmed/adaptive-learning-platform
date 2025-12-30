package com.adaptivelearning.users.repository;

import com.adaptivelearning.models.entity.SensoryProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for SensoryProfile entity operations
 */
@Repository
public interface SensoryProfileRepository extends JpaRepository<SensoryProfile, Long> {
}