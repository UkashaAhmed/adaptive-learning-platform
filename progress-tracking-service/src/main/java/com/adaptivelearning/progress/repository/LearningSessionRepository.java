package com.adaptivelearning.progress.repository;

import com.adaptivelearning.models.entity.LearningSession;
import com.adaptivelearning.models.enums.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for LearningSession entities
 */
@Repository
public interface LearningSessionRepository extends JpaRepository<LearningSession, Long> {
    
    List<LearningSession> findByChildIdOrderByStartTimeDesc(Long childId);
    
    List<LearningSession> findByChildIdAndCompletedTrueOrderByStartTimeDesc(Long childId);
    
    @Query("SELECT ls FROM LearningSession ls WHERE ls.child.id = :childId AND ls.startTime >= :startDate AND ls.startTime <= :endDate ORDER BY ls.startTime DESC")
    List<LearningSession> findByChildIdAndDateRange(@Param("childId") Long childId, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT ls FROM LearningSession ls WHERE ls.child.id = :childId AND ls.subject = :subject AND ls.completed = true ORDER BY ls.startTime DESC")
    List<LearningSession> findByChildIdAndSubjectAndCompletedTrue(@Param("childId") Long childId, @Param("subject") Subject subject);
    
    @Query("SELECT ls FROM LearningSession ls WHERE ls.child.id = :childId AND ls.subject = :subject ORDER BY ls.startTime DESC")
    List<LearningSession> findByChildIdAndSubject(@Param("childId") Long childId, @Param("subject") Subject subject);
    
    @Query("SELECT COUNT(ls) FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true")
    Long countCompletedSessionsByChildId(@Param("childId") Long childId);
    
    @Query("SELECT SUM(ls.durationMinutes) FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true")
    Long sumDurationMinutesByChildId(@Param("childId") Long childId);
    
    @Query("SELECT AVG(ls.accuracyPercentage) FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true AND ls.accuracyPercentage IS NOT NULL")
    Double averageAccuracyByChildId(@Param("childId") Long childId);
    
    @Query("SELECT AVG(ls.focusScore) FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true AND ls.focusScore IS NOT NULL")
    Double averageFocusScoreByChildId(@Param("childId") Long childId);
    
    @Query("SELECT AVG(ls.engagementScore) FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true AND ls.engagementScore IS NOT NULL")
    Double averageEngagementScoreByChildId(@Param("childId") Long childId);
    
    @Query("SELECT ls FROM LearningSession ls WHERE ls.child.id = :childId AND ls.completed = true ORDER BY ls.startTime DESC LIMIT 1")
    LearningSession findLastCompletedSessionByChildId(@Param("childId") Long childId);
}