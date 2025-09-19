package com.ipodigest.notifier.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "ipo_news_articles")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IpoNewsArticle {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ipo_event_id", nullable = false)
    private IpoEvent ipoEvent;
    
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "summary", columnDefinition = "TEXT")
    private String summary;
    
    @Column(name = "url", nullable = false)
    private String url;
    
    @Column(name = "source", nullable = false)
    private String source;
    
    @Column(name = "published_at", nullable = false)
    private LocalDateTime publishedAt;
    
    @Column(name = "sentiment_score")
    private Double sentimentScore;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private ArticleCategory category;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum ArticleCategory {
        ANALYSIS,
        NEWS,
        OPINION,
        MARKET_UPDATE,
        REGULATORY
    }
}