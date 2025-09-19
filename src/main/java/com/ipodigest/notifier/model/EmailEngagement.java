package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "email_engagement")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailEngagement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "email_log_id")
    private Long emailLogId;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type")
    private EventType eventType;
    
    @Column(name = "timestamp")
    private LocalDateTime timestamp;
    
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;
    
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    
    public enum EventType {
        SENT, DELIVERED, OPENED, CLICKED, BOUNCED, UNSUBSCRIBED
    }
    
    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}