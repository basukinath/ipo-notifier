package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.dto.SubscriberDto;
import com.ipodigest.notifier.dto.SubscriptionRequestDto;
import com.ipodigest.notifier.dto.UnsubscribeRequestDto;
import com.ipodigest.notifier.dto.VerificationRequestDto;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.service.EmailService;
import com.ipodigest.notifier.service.SubscriberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/subscribers")
@RequiredArgsConstructor
@Slf4j
public class SubscriberController {
    
    private final SubscriberService subscriberService;
    private final EmailService emailService;
    

    @PostMapping
    public ResponseEntity<?> subscribe(@Valid @RequestBody SubscriptionRequestDto request) {
        log.info("Received subscription request for: {}", request.getEmail());
        
        try {
            // Check if email already exists and is verified
            if (subscriberService.emailExists(request.getEmail())) {
                Subscriber existingSubscriber = subscriberService.findByEmail(request.getEmail());
                if (existingSubscriber.getVerified() && !existingSubscriber.getUnsubscribed()) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Email is already subscribed");
                    response.put("status", "already_subscribed");
                    return ResponseEntity.ok(response);
                }
            }
            
            // Create or regenerate verification token
            Subscriber subscriber = subscriberService.createSubscriber(request.getEmail());
            
            // Send verification email
            boolean emailSent = emailService.sendVerificationEmail(subscriber);
            
            // Return appropriate response
            Map<String, Object> response = new HashMap<>();
            
            if (emailSent) {
                response.put("message", "Please check your email to verify your subscription");
                response.put("status", "verification_sent");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "Failed to send verification email, please try again later");
                response.put("status", "email_failed");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            log.error("Error processing subscription request: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Failed to process subscription request"));
        }
    }
    

    @PostMapping("/verify")
    public ResponseEntity<?> verifyEmail(@Valid @RequestBody VerificationRequestDto request) {
        log.info("Received verification request");
        
        try {
            Subscriber subscriber = subscriberService.verifySubscriber(request.getToken());
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Email successfully verified");
            response.put("email", subscriber.getEmail());
            response.put("status", "verified");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error verifying email: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }
    

    @PostMapping("/unsubscribe")
    public ResponseEntity<?> unsubscribe(@Valid @RequestBody UnsubscribeRequestDto request) {
        log.info("Received unsubscribe request");
        
        try {
            boolean unsubscribed = subscriberService.unsubscribe(request.getToken());
            
            Map<String, Object> response = new HashMap<>();
            if (unsubscribed) {
                response.put("message", "Successfully unsubscribed");
                response.put("status", "unsubscribed");
                return ResponseEntity.ok(response);
            } else {
                response.put("message", "Failed to unsubscribe");
                response.put("status", "error");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            log.error("Error unsubscribing: {}", e.getMessage(), e);
            Map<String, String> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", "error");
            return ResponseEntity.badRequest().body(response);
        }
    }
    

    @GetMapping("/verify")
    public ResponseEntity<?> verifyEmailGet(@RequestParam String token) {
        log.info("Received verification request via GET");
        VerificationRequestDto request = new VerificationRequestDto(token);
        return verifyEmail(request);
    }
    

    @GetMapping("/unsubscribe")
    public ResponseEntity<?> unsubscribeGet(@RequestParam String token) {
        log.info("Received unsubscribe request via GET");
        UnsubscribeRequestDto request = new UnsubscribeRequestDto(token);
        return unsubscribe(request);
    }
}