package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.security.JwtTokenUtil;
import com.ipodigest.notifier.service.impl.SubscriberServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class SubscriberServiceTest {

    @Mock
    private SubscriberRepository subscriberRepository;
    
    @Mock
    private JwtTokenUtil jwtTokenUtil;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private SubscriberServiceImpl subscriberService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void shouldRegisterNewSubscriberAndSendVerificationEmail() {
        // Arrange
        String email = "test@example.com";
        String verificationToken = UUID.randomUUID().toString();
        
        when(subscriberRepository.findByEmail(email)).thenReturn(Optional.empty());
        when(jwtTokenUtil.generateVerificationToken(any())).thenReturn(verificationToken);
        when(subscriberRepository.save(any(Subscriber.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        boolean result = subscriberService.registerSubscriber(email);
        
        // Assert
        assertTrue(result);
        verify(emailService, times(1)).sendVerificationEmail(eq(email), eq(verificationToken));
        verify(subscriberRepository, times(1)).save(any(Subscriber.class));
    }
    
    @Test
    void shouldNotRegisterAlreadyVerifiedSubscriber() {
        // Arrange
        String email = "existing@example.com";
        Subscriber existingSubscriber = new Subscriber();
        existingSubscriber.setEmail(email);
        existingSubscriber.setVerified(true);
        existingSubscriber.setActive(true);
        
        when(subscriberRepository.findByEmail(email)).thenReturn(Optional.of(existingSubscriber));
        
        // Act
        boolean result = subscriberService.registerSubscriber(email);
        
        // Assert
        assertFalse(result);
        verify(emailService, never()).sendVerificationEmail(any(), any());
        verify(subscriberRepository, never()).save(any(Subscriber.class));
    }
    
    @Test
    void shouldResendVerificationEmailForUnverifiedSubscriber() {
        // Arrange
        String email = "unverified@example.com";
        String newVerificationToken = UUID.randomUUID().toString();
        
        Subscriber existingSubscriber = new Subscriber();
        existingSubscriber.setEmail(email);
        existingSubscriber.setVerified(false);
        existingSubscriber.setVerificationSentAt(LocalDateTime.now().minusDays(1));
        
        when(subscriberRepository.findByEmail(email)).thenReturn(Optional.of(existingSubscriber));
        when(jwtTokenUtil.generateVerificationToken(any())).thenReturn(newVerificationToken);
        when(subscriberRepository.save(any(Subscriber.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        boolean result = subscriberService.registerSubscriber(email);
        
        // Assert
        assertTrue(result);
        verify(emailService, times(1)).sendVerificationEmail(eq(email), eq(newVerificationToken));
        verify(subscriberRepository, times(1)).save(any(Subscriber.class));
    }
    
    @Test
    void shouldVerifySubscriberWithValidToken() {
        // Arrange
        String email = "verify@example.com";
        String token = "valid-token";
        
        Subscriber subscriber = new Subscriber();
        subscriber.setEmail(email);
        subscriber.setVerified(false);
        
        when(jwtTokenUtil.validateVerificationTokenAndGetEmail(token)).thenReturn(email);
        when(subscriberRepository.findByEmail(email)).thenReturn(Optional.of(subscriber));
        when(subscriberRepository.save(any(Subscriber.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        boolean result = subscriberService.verifySubscriber(token);
        
        // Assert
        assertTrue(result);
        assertTrue(subscriber.isVerified());
        assertTrue(subscriber.isActive());
        assertNotNull(subscriber.getVerifiedAt());
        verify(subscriberRepository, times(1)).save(subscriber);
    }
    
    @Test
    void shouldReturnFalseWhenVerifyingWithInvalidToken() {
        // Arrange
        String token = "invalid-token";
        
        when(jwtTokenUtil.validateVerificationTokenAndGetEmail(token)).thenReturn(null);
        
        // Act
        boolean result = subscriberService.verifySubscriber(token);
        
        // Assert
        assertFalse(result);
        verify(subscriberRepository, never()).findByEmail(any());
        verify(subscriberRepository, never()).save(any());
    }
    
    @Test
    void shouldUnsubscribeWithValidToken() {
        // Arrange
        String email = "active@example.com";
        String token = "valid-unsubscribe-token";
        
        Subscriber subscriber = new Subscriber();
        subscriber.setEmail(email);
        subscriber.setVerified(true);
        subscriber.setActive(true);
        
        when(jwtTokenUtil.validateUnsubscribeTokenAndGetEmail(token)).thenReturn(email);
        when(subscriberRepository.findByEmail(email)).thenReturn(Optional.of(subscriber));
        when(subscriberRepository.save(any(Subscriber.class))).thenAnswer(i -> i.getArgument(0));
        
        // Act
        boolean result = subscriberService.unsubscribe(token);
        
        // Assert
        assertTrue(result);
        assertFalse(subscriber.isActive());
        assertNotNull(subscriber.getUnsubscribedAt());
        verify(subscriberRepository, times(1)).save(subscriber);
    }
    
    @Test
    void shouldReturnFalseWhenUnsubscribingWithInvalidToken() {
        // Arrange
        String token = "invalid-unsubscribe-token";
        
        when(jwtTokenUtil.validateUnsubscribeTokenAndGetEmail(token)).thenReturn(null);
        
        // Act
        boolean result = subscriberService.unsubscribe(token);
        
        // Assert
        assertFalse(result);
        verify(subscriberRepository, never()).findByEmail(any());
        verify(subscriberRepository, never()).save(any());
    }
}