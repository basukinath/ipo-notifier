package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class SentimentDto {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SentimentScore {
        private String sentiment;
        private BigDecimal score;
        private BigDecimal confidence;
        private Integer positiveWords;
        private Integer negativeWords;
        private LocalDateTime analyzedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MarketSentiment {
        private String overallSentiment;
        private BigDecimal sentimentScore;
        private BigDecimal confidence;
        private Integer articlesAnalyzed;
        private List<String> keyTopics;
        private LocalDateTime analyzedAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IpoSentimentAnalysis {
        private Long ipoId;
        private String companyName;
        private SentimentScore newsSentiment;
        private SentimentScore socialSentiment;
        private MarketSentiment marketSentiment;
        private BigDecimal overallSentimentScore;
        private String recommendation;
    }
}