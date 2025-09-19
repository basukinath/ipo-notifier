package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.dto.SubscriberDto;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.security.JwtUtils;
import com.ipodigest.notifier.service.SubscriberService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SubscriberServiceImpl implements SubscriberService {

    private final SubscriberRepository subscriberRepository;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public Subscriber createSubscriber(String email) {
        log.info("Creating new subscriber with email: {}", email);
        
        if (subscriberRepository.existsByEmail(email)) {
            Subscriber existingSubscriber = subscriberRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalStateException("Subscriber exists but could not be found"));
            
            if (existingSubscriber.getVerified()) {
                log.info("Subscriber already exists and is verified: {}", email);
                return existingSubscriber;
            } else {
                log.info("Subscriber exists but is not verified, regenerating verification token: {}", email);
                return regenerateVerificationToken(email);
            }
        }
        
        // Create new verification token
        String verificationToken = jwtUtils.generateToken(email, JwtUtils.TokenType.VERIFICATION);
        LocalDateTime tokenExpiry = jwtUtils.generateTokenExpiry(24); // 24 hours expiry
        
        // Create and save new subscriber
        Subscriber subscriber = Subscriber.builder()
                .email(email)
                .verified(false)
                .unsubscribed(false)
                .verificationToken(verificationToken)
                .verificationTokenExpiry(tokenExpiry)
                .build();
        
        subscriber = subscriberRepository.save(subscriber);
        log.info("Created new subscriber with ID: {}", subscriber.getId());
        
        return subscriber;
    }

    @Override
    @Transactional
    public Subscriber verifySubscriber(String token) {
        log.info("Verifying subscriber with token");
        
        // Find subscriber by token
        Subscriber subscriber = subscriberRepository.findByVerificationToken(token)
                .orElseThrow(() -> new EntityNotFoundException("Invalid verification token"));
        
        // Check if token is expired
        if (subscriber.getVerificationTokenExpiry().isBefore(LocalDateTime.now())) {
            log.warn("Verification token expired for subscriber: {}", subscriber.getEmail());
            throw new IllegalStateException("Verification token has expired");
        }
        
        // Validate JWT token
        if (!jwtUtils.validateToken(token) || 
                !jwtUtils.getTokenType(token).equals(JwtUtils.TokenType.VERIFICATION)) {
            log.warn("Invalid verification token for subscriber: {}", subscriber.getEmail());
            throw new IllegalStateException("Invalid or incorrect token type");
        }
        
        // Verify subscriber
        subscriber.setVerified(true);
        subscriber.setVerificationToken(null); // Clear the token once used
        subscriber.setVerificationTokenExpiry(null);
        
        // Generate unsubscribe token
        subscriber = generateUnsubscribeToken(subscriber);
        
        log.info("Successfully verified subscriber: {}", subscriber.getEmail());
        return subscriberRepository.save(subscriber);
    }

    @Override
    @Transactional
    public boolean unsubscribe(String token) {
        log.info("Processing unsubscribe request with token");
        
        // Find subscriber by unsubscribe token
        Subscriber subscriber = subscriberRepository.findByUnsubscribeToken(token)
                .orElseThrow(() -> new EntityNotFoundException("Invalid unsubscribe token"));
        
        // Validate JWT token
        if (!jwtUtils.validateToken(token) || 
                !jwtUtils.getTokenType(token).equals(JwtUtils.TokenType.UNSUBSCRIBE)) {
            log.warn("Invalid unsubscribe token for subscriber: {}", subscriber.getEmail());
            throw new IllegalStateException("Invalid or incorrect token type");
        }
        
        // Unsubscribe user
        subscriber.setUnsubscribed(true);
        subscriberRepository.save(subscriber);
        
        log.info("Successfully unsubscribed subscriber: {}", subscriber.getEmail());
        return true;
    }

    @Override
    public Subscriber findByEmail(String email) {
        log.info("Finding subscriber by email: {}", email);
        return subscriberRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Subscriber not found with email: " + email));
    }

    @Override
    public List<Subscriber> findAllActiveSubscribers() {
        log.info("Finding all active subscribers");
        return subscriberRepository.findAllActiveSubscribers();
    }

    @Override
    @Transactional
    public Subscriber updatePreferences(Long subscriberId, String preferencesJson) {
        log.info("Updating preferences for subscriber ID: {}", subscriberId);
        
        Subscriber subscriber = subscriberRepository.findById(subscriberId)
                .orElseThrow(() -> new EntityNotFoundException("Subscriber not found with ID: " + subscriberId));
        
        subscriber.setPreferencesJson(preferencesJson);
        return subscriberRepository.save(subscriber);
    }

    @Override
    @Transactional
    public Subscriber regenerateVerificationToken(String email) {
        log.info("Regenerating verification token for email: {}", email);
        
        Subscriber subscriber = subscriberRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("Subscriber not found with email: " + email));
        
        // Create new verification token
        String verificationToken = jwtUtils.generateToken(email, JwtUtils.TokenType.VERIFICATION);
        LocalDateTime tokenExpiry = jwtUtils.generateTokenExpiry(24); // 24 hours expiry
        
        subscriber.setVerificationToken(verificationToken);
        subscriber.setVerificationTokenExpiry(tokenExpiry);
        
        return subscriberRepository.save(subscriber);
    }

    @Override
    @Transactional
    public Subscriber generateUnsubscribeToken(Subscriber subscriber) {
        log.info("Generating unsubscribe token for subscriber: {}", subscriber.getEmail());
        
        String unsubscribeToken = jwtUtils.generateToken(subscriber.getEmail(), JwtUtils.TokenType.UNSUBSCRIBE);
        subscriber.setUnsubscribeToken(unsubscribeToken);
        
        return subscriber; // Not saving, caller should save
    }

    @Override
    public boolean emailExists(String email) {
        return subscriberRepository.existsByEmail(email);
    }

    @Override
    public SubscriberDto mapToDto(Subscriber subscriber) {
        return SubscriberDto.builder()
                .id(subscriber.getId())
                .email(subscriber.getEmail())
                .verified(subscriber.getVerified())
                .unsubscribed(subscriber.getUnsubscribed())
                .preferencesJson(subscriber.getPreferencesJson())
                .build();
    }
}