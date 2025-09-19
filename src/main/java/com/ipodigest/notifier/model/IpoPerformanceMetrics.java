package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "ipo_performance_metrics")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpoPerformanceMetrics {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "ipo_id")
    private Long ipoId;
    
    @Column(name = "listing_date")
    private LocalDate listingDate;
    
    @Column(name = "listing_price", precision = 10, scale = 2)
    private BigDecimal listingPrice;
    
    @Column(name = "first_day_close", precision = 10, scale = 2)
    private BigDecimal firstDayClose;
    
    @Column(name = "subscription_rate", precision = 5, scale = 2)
    private BigDecimal subscriptionRate;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}