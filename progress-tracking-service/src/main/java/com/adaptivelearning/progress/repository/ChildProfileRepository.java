package com.adaptivelearning.progress.repository;

import com.adaptivelearning.models.entity.ChildProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for ChildProfile entities
 */
@Repository
public interface ChildProfileRepository extends JpaRepository<ChildProfile, Long> {
    
    Optional<ChildProfile> findByIdAndActiveTrue(Long id);
    
    List<ChildProfile> findByActiveTrue();
    
    @Query("SELECT cp FROM ChildProfile cp WHERE cp.teacherEmail = :teacherEmail AND cp.active = true")
    List<ChildProfile> findByTeacherEmail(@Param("teacherEmail") String teacherEmail);
    
    @Query("SELECT cp FROM ChildProfile cp WHERE cp.parentEmail = :parentEmail AND cp.active = true")
    List<ChildProfile> findByParentEmail(@Param("parentEmail") String parentEmail);
}