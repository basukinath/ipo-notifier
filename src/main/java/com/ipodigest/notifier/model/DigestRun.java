package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "digest_runs")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DigestRun {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "run_date", nullable = false)
    private LocalDate runDate;
    
    @Column(name = "window_start", nullable = false)
    private LocalDate windowStart;
    
    @Column(name = "window_end", nullable = false)
    private LocalDate windowEnd;
    
    @Column(name = "count_sent")
    private Integer countSent;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private DigestStatus status;
    
    @Column(name = "error_summary", columnDefinition = "TEXT")
    private String errorSummary;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    // Enum for Digest Status
    public enum DigestStatus {
        SUCCESS,
        ERROR,
        PARTIAL_SUCCESS
    }
}