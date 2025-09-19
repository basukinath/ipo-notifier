package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.UserEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserEventRepository extends JpaRepository<UserEvent, Long> {
    
    List<UserEvent> findByUserIdAndEventType(Long userId, String eventType);
    
    List<UserEvent> findByEventTypeAndTimestampBetween(String eventType, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT COUNT(e) FROM UserEvent e WHERE e.eventType = :eventType AND e.timestamp >= :since")
    long countByEventTypeAndTimestampAfter(@Param("eventType") String eventType, @Param("since") LocalDateTime since);
    
    List<UserEvent> findBySessionId(String sessionId);
    
    @Query("SELECT e.eventType, COUNT(e) FROM UserEvent e WHERE e.timestamp >= :since GROUP BY e.eventType")
    List<Object[]> getEventTypeCountsSince(@Param("since") LocalDateTime since);
}