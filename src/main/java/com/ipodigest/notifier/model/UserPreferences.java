package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user_preferences")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPreferences {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "subscriber_id", unique = true)
    private Long subscriberId;
    
    @ElementCollection
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "user_ipo_types", joinColumns = @JoinColumn(name = "preferences_id"))
    @Column(name = "ipo_type")
    private List<IpoEvent.IpoType> preferredIpoTypes;
    
    @ElementCollection
    @CollectionTable(name = "user_sectors", joinColumns = @JoinColumn(name = "preferences_id"))
    @Column(name = "sector")
    private List<String> preferredSectors;
    
    @Column(name = "min_price")
    private BigDecimal minPrice;
    
    @Column(name = "max_price")
    private BigDecimal maxPrice;
    
    @Column(name = "min_issue_size")
    private BigDecimal minIssueSize;
    
    @Column(name = "max_issue_size")
    private BigDecimal maxIssueSize;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_frequency")
    private NotificationFrequency notificationFrequency;
    
    @Column(name = "digest_enabled")
    private Boolean digestEnabled;
    
    @Column(name = "breaking_news_enabled")
    private Boolean breakingNewsEnabled;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum NotificationFrequency {
        IMMEDIATE, DAILY, WEEKLY
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (digestEnabled == null) digestEnabled = true;
        if (breakingNewsEnabled == null) breakingNewsEnabled = true;
        if (notificationFrequency == null) notificationFrequency = NotificationFrequency.DAILY;
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}