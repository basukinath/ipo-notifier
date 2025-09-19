package com.ipodigest.notifier.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PaymentDto {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentRequest {
        private BigDecimal amount;
        private String currency;
        private String planId;
        private String userEmail;
        private String description;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentResponse {
        private String paymentId;
        private String status;
        private BigDecimal amount;
        private String currency;
        private String paymentUrl;
        private LocalDateTime expiresAt;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentStatus {
        private String paymentId;
        private String status;
        private LocalDateTime verifiedAt;
        private String failureReason;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubscriptionPlan {
        private String planId;
        private String name;
        private BigDecimal price;
        private String currency;
        private String interval;
        private List<String> features;
        private Boolean isActive;
    }
}