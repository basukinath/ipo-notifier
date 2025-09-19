package com.ipodigest.notifier.notification;

import com.ipodigest.notifier.notification.channels.WebhookNotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WebhookNotificationChannelTest {

    private WebhookNotificationChannel webhookChannel;
    
    @BeforeEach
    void setUp() {
        webhookChannel = new WebhookNotificationChannel();
    }
    
    @Test
    void shouldReturnCorrectChannelType() {
        assertEquals(ChannelType.WEBHOOK, webhookChannel.getChannelType());
    }
    
    @Test
    void shouldAlwaysBeAvailable() {
        assertTrue(webhookChannel.isAvailable());
    }
    
    @Test
    void shouldValidateHttpsUrl() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .webhookUrl("https://example.com/webhook")
                .enabledChannels(Set.of(ChannelType.WEBHOOK))
                .build();
        
        assertTrue(webhookChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldValidateHttpUrl() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .webhookUrl("http://localhost:8080/webhook")
                .enabledChannels(Set.of(ChannelType.WEBHOOK))
                .build();
        
        assertTrue(webhookChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldNotValidateInvalidUrl() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .webhookUrl("invalid-url")
                .enabledChannels(Set.of(ChannelType.WEBHOOK))
                .build();
        
        assertFalse(webhookChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldNotValidateNullUrl() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .enabledChannels(Set.of(ChannelType.WEBHOOK))
                .build();
        
        assertFalse(webhookChannel.validateSubscriber(subscriber));
    }
}