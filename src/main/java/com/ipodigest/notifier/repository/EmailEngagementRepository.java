package com.ipodigest.notifier.repository;

import com.ipodigest.notifier.model.EmailEngagement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmailEngagementRepository extends JpaRepository<EmailEngagement, Long> {
    
    List<EmailEngagement> findByEmailLogId(Long emailLogId);
    
    List<EmailEngagement> findByEventType(EmailEngagement.EventType eventType);
    
    long countByEventType(EmailEngagement.EventType eventType);
    
    long countByEventTypeAndTimestampBetween(EmailEngagement.EventType eventType, LocalDateTime start, LocalDateTime end);
    
    List<EmailEngagement> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}