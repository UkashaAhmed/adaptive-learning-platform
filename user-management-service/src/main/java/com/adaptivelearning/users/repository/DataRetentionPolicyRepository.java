package com.adaptivelearning.users.repository;

import com.adaptivelearning.models.entity.DataRetentionPolicy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for managing data retention policies
 */
@Repository
public interface DataRetentionPolicyRepository extends JpaRepository<DataRetentionPolicy, Long> {
    
    /**
     * Find retention policy by data type
     */
    Optional<DataRetentionPolicy> findByDataType(String dataType);
    
    /**
     * Check if retention policy exists for data type
     */
    boolean existsByDataType(String dataType);
    
    /**
     * Find all active retention policies
     */
    List<DataRetentionPolicy> findByActiveTrue();
    
    /**
     * Find retention policies by retention period range
     */
    List<DataRetentionPolicy> findByRetentionPeriodDaysBetween(Integer minDays, Integer maxDays);
}