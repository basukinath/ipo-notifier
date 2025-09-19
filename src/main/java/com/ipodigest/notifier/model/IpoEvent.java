package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ipo_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpoEvent {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "company_name", nullable = false)
    private String companyName;
    
    @Column(name = "symbol")
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private IpoType type;
    
    @Column(name = "open_date")
    private LocalDate openDate;
    
    @Column(name = "close_date")
    private LocalDate closeDate;
    
    @Column(name = "listing_date")
    private LocalDate listingDate;
    
    @Column(name = "listing_price", precision = 15, scale = 2)
    private BigDecimal listingPrice;
    
    @Column(name = "price_band_min", precision = 15, scale = 2)
    private BigDecimal priceBandMin;
    
    @Column(name = "price_band_max", precision = 15, scale = 2)
    private BigDecimal priceBandMax;
    
    @Column(name = "lot_size")
    private Integer lotSize;
    
    @Column(name = "issue_size", precision = 15, scale = 2)
    private BigDecimal issueSize;
    
    @ElementCollection
    @CollectionTable(
            name = "ipo_exchanges",
            joinColumns = @JoinColumn(name = "ipo_event_id")
    )
    @Column(name = "exchange")
    private List<String> exchanges = new ArrayList<>();
    
    @Column(name = "registrar")
    private String registrar;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private IpoStatus status;
    
    @Column(name = "final_notification_sent", nullable = false)
    private Boolean finalNotificationSent = false;
    
    @ElementCollection
    @CollectionTable(
            name = "ipo_source_urls",
            joinColumns = @JoinColumn(name = "ipo_event_id")
    )
    @Column(name = "url")
    private List<String> sourceUrls = new ArrayList<>();
    
    @Column(name = "last_verified_at")
    private LocalDateTime lastVerifiedAt;
    
    @Column(name = "hash_fingerprint", unique = true, nullable = false)
    private String hashFingerprint;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum IpoType {
        MAINBOARD,
        SME
    }
    
    public enum IpoStatus {
        UPCOMING,
        OPEN,
        CLOSED,
        LISTED,
        CANCELLED
    }
    
    public boolean isListed() {
        return status == IpoStatus.LISTED;
    }
    
    public boolean shouldSendFinalNotification() {
        return isListed() && !finalNotificationSent;
    }
}