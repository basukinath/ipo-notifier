package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class AnalyticsDto {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubscriberStats {
        private Long totalSubscribers;
        private Long activeSubscribers;
        private Long verifiedSubscribers;
        private BigDecimal verificationRate;
        private BigDecimal churnRate;
        private List<GrowthData> growthData;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GrowthData {
        private LocalDate date;
        private Long newSubscribers;
        private Long totalSubscribers;
        private Long unsubscribes;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class IpoPerformance {
        private Long totalIpos;
        private BigDecimal averageListingGains;
        private BigDecimal successRate;
        private Map<String, Long> sectorDistribution;
        private List<PerformanceData> performanceData;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceData {
        private String companyName;
        private BigDecimal listingGains;
        private BigDecimal subscriptionRate;
        private LocalDate listingDate;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmailStats {
        private Long totalEmailsSent;
        private BigDecimal deliveryRate;
        private BigDecimal openRate;
        private BigDecimal clickRate;
        private BigDecimal bounceRate;
        private List<EngagementData> engagementData;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EngagementData {
        private LocalDate date;
        private Long sent;
        private Long delivered;
        private Long opened;
        private Long clicked;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SystemHealth {
        private BigDecimal apiResponseTime;
        private BigDecimal uptime;
        private BigDecimal errorRate;
        private Long totalRequests;
        private Map<String, Object> metrics;
    }
}