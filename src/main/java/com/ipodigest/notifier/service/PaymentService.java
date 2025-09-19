package com.ipodigest.notifier.service;

import com.ipodigest.notifier.dto.PaymentDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    public PaymentDto.PaymentResponse createPayment(PaymentDto.PaymentRequest request) {
        // Mock payment processing - integrate with Razorpay/Stripe
        String paymentId = "pay_" + UUID.randomUUID().toString().substring(0, 8);
        
        return PaymentDto.PaymentResponse.builder()
                .paymentId(paymentId)
                .status("CREATED")
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .paymentUrl("https://checkout.razorpay.com/v1/checkout.js")
                .expiresAt(LocalDateTime.now().plusMinutes(15))
                .build();
    }
    
    public PaymentDto.PaymentStatus verifyPayment(String paymentId) {
        // Mock payment verification
        return PaymentDto.PaymentStatus.builder()
                .paymentId(paymentId)
                .status("SUCCESS")
                .verifiedAt(LocalDateTime.now())
                .build();
    }
    
    public PaymentDto.SubscriptionPlan createSubscriptionPlan(String planType) {
        return switch (planType.toUpperCase()) {
            case "BASIC" -> PaymentDto.SubscriptionPlan.builder()
                    .planId("basic_monthly")
                    .name("Basic Plan")
                    .price(BigDecimal.valueOf(99))
                    .currency("INR")
                    .interval("MONTHLY")
                    .features(java.util.List.of("Email notifications", "Basic analytics"))
                    .build();
            case "PREMIUM" -> PaymentDto.SubscriptionPlan.builder()
                    .planId("premium_monthly")
                    .name("Premium Plan")
                    .price(BigDecimal.valueOf(299))
                    .currency("INR")
                    .interval("MONTHLY")
                    .features(java.util.List.of("All notifications", "Advanced analytics", "AI predictions"))
                    .build();
            default -> throw new IllegalArgumentException("Invalid plan type: " + planType);
        };
    }
}