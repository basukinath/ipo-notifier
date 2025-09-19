package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ipo_subscriptions", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"subscriber_id", "ipo_event_id"}, name = "uk_subscriber_ipo")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpoSubscription {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscriber_id", nullable = false)
    private Subscriber subscriber;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ipo_event_id", nullable = false)
    private IpoEvent ipoEvent;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_frequency", nullable = false)
    private NotificationFrequency frequency;
    
    @Column(name = "active", nullable = false)
    private Boolean active;
    
    @Column(name = "last_notification_sent")
    private LocalDateTime lastNotificationSent;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum NotificationFrequency {
        DAILY,
        WEEKLY,
        ON_UPDATES_ONLY
    }
}