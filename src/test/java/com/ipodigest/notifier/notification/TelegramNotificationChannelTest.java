package com.ipodigest.notifier.notification;

import com.ipodigest.notifier.notification.channels.TelegramNotificationChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class TelegramNotificationChannelTest {

    private TelegramNotificationChannel telegramChannel;
    
    @BeforeEach
    void setUp() {
        telegramChannel = new TelegramNotificationChannel();
        ReflectionTestUtils.setField(telegramChannel, "botToken", "test_token");
        ReflectionTestUtils.setField(telegramChannel, "botUsername", "test_bot");
    }
    
    @Test
    void shouldReturnCorrectChannelType() {
        assertEquals(ChannelType.TELEGRAM, telegramChannel.getChannelType());
    }
    
    @Test
    void shouldBeAvailableWhenConfigured() {
        assertTrue(telegramChannel.isAvailable());
    }
    
    @Test
    void shouldNotBeAvailableWhenNotConfigured() {
        ReflectionTestUtils.setField(telegramChannel, "botToken", "");
        assertFalse(telegramChannel.isAvailable());
    }
    
    @Test
    void shouldValidateSubscriberWithChatId() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .telegramChatId("123456789")
                .enabledChannels(Set.of(ChannelType.TELEGRAM))
                .build();
        
        assertTrue(telegramChannel.validateSubscriber(subscriber));
    }
    
    @Test
    void shouldNotValidateSubscriberWithoutChatId() {
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .enabledChannels(Set.of(ChannelType.TELEGRAM))
                .build();
        
        assertFalse(telegramChannel.validateSubscriber(subscriber));
    }
}