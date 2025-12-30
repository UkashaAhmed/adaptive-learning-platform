package com.adaptivelearning.progress.repository;

import com.adaptivelearning.models.entity.BehavioralEvent;
import com.adaptivelearning.models.enums.BehavioralEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for BehavioralEvent entities
 */
@Repository
public interface BehavioralEventRepository extends JpaRepository<BehavioralEvent, Long> {
    
    List<BehavioralEvent> findByChildIdOrderByTimestampDesc(Long childId);
    
    @Query("SELECT be FROM BehavioralEvent be WHERE be.child.id = :childId AND be.timestamp >= :startDate AND be.timestamp <= :endDate ORDER BY be.timestamp DESC")
    List<BehavioralEvent> findByChildIdAndDateRange(@Param("childId") Long childId, 
                                                   @Param("startDate") LocalDateTime startDate, 
                                                   @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT be FROM BehavioralEvent be WHERE be.child.id = :childId AND be.eventType = :eventType ORDER BY be.timestamp DESC")
    List<BehavioralEvent> findByChildIdAndEventType(@Param("childId") Long childId, @Param("eventType") BehavioralEventType eventType);
    
    @Query("SELECT be.eventType, COUNT(be) FROM BehavioralEvent be WHERE be.child.id = :childId AND be.timestamp >= :startDate GROUP BY be.eventType")
    List<Object[]> countEventTypesByChildIdAndDateRange(@Param("childId") Long childId, @Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT be FROM BehavioralEvent be WHERE be.child.id = :childId AND be.adaptationTriggered = true ORDER BY be.timestamp DESC")
    List<BehavioralEvent> findAdaptationTriggeringEventsByChildId(@Param("childId") Long childId);
    
    @Query("SELECT be FROM BehavioralEvent be WHERE be.child.id = :childId AND be.sessionId = :sessionId ORDER BY be.timestamp ASC")
    List<BehavioralEvent> findByChildIdAndSessionId(@Param("childId") Long childId, @Param("sessionId") String sessionId);
}