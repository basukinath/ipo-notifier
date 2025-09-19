package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class PredictionDto {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IpoSuccessPrediction {
        private String symbol;
        private BigDecimal predictedListingGains;
        private BigDecimal subscriptionRatePrediction;
        private BigDecimal confidenceScore;
        private List<String> keyFactors;
        private String riskLevel;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MarketTrends {
        private String trendDirection;
        private BigDecimal marketSentiment;
        private List<SectorTrend> sectorTrends;
        private Map<String, Object> indicators;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectorTrend {
        private String sector;
        private String trend;
        private BigDecimal growthPrediction;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChurnPrediction {
        private BigDecimal churnRisk;
        private List<String> riskFactors;
        private List<String> retentionStrategies;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RiskAssessment {
        private String riskLevel;
        private BigDecimal riskScore;
        private List<String> riskFactors;
        private List<String> mitigationStrategies;
    }
}