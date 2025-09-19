package com.ipodigest.notifier.notification;

import com.ipodigest.notifier.notification.channels.SmsNotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmsNotificationChannelTest {

    private SmsNotificationChannel smsChannel;
    
    @BeforeEach
    void setUp() {
        smsChannel = new SmsNotificationChannel();
        ReflectionTestUtils.setField(smsChannel, "accountSid", "test_sid");
        ReflectionTestUtils.setField(smsChannel, "authToken", "test_token");
        ReflectionTestUtils.setField(smsChannel, "fromPhoneNumber", "+1234567890");
    }
    
    @Test
    void shouldReturnCorrectChannelType() {
        assertEquals(ChannelType.SMS, smsChannel.getChannelType());
    }
    
    @Test
    void shouldBeAvailableWhenConfigured() {
        assertTrue(smsChannel.isAvailable());
    }
    
    @Test
    void shouldNotBeAvailableWhenNotConfigured() {
        ReflectionTestUtils.setField(smsChannel, "accountSid", "");
        assertFalse(smsChannel.isAvailable());
    }
    
    @Test
    void shouldValidateE164PhoneNumber() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .phoneNumber("+1234567890")
                .enabledChannels(Set.of(ChannelType.SMS))
                .build();
        
        assertTrue(smsChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldNotValidateInvalidPhoneNumber() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .phoneNumber("1234567890") // Missing +
                .enabledChannels(Set.of(ChannelType.SMS))
                .build();
        
        assertFalse(smsChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldNotValidateNullPhoneNumber() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .enabledChannels(Set.of(ChannelType.SMS))
                .build();
        
        assertFalse(smsChannel.validateSubscriber(subscriber));
    }
}