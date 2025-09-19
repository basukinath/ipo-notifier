package com.ipodigest.notifier.notification;

import com.ipodigest.notifier.notification.impl.NotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationChannel emailChannel;
    
    @Mock
    private NotificationChannel telegramChannel;
    
    private NotificationServiceImpl notificationService;
    
    @BeforeEach
    void setUp() {
        when(emailChannel.getChannelType()).thenReturn(ChannelType.EMAIL);
        when(telegramChannel.getChannelType()).thenReturn(ChannelType.TELEGRAM);
        
        notificationService = new NotificationServiceImpl(List.of(emailChannel, telegramChannel));
    }
    
    @Test
    void shouldSendNotificationToAllEnabledChannels() {
        // Given
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .id(1L)
                .email("test@example.com")
                .telegramChatId("123456")
                .enabledChannels(Set.of(ChannelType.EMAIL, ChannelType.TELEGRAM))
                .build();
        
        NotificationMessage message = NotificationMessage.builder()
                .title("Test")
                .content("Test message")
                .type(NotificationMessage.MessageType.ALERT)
                .build();
        
        when(emailChannel.isAvailable()).thenReturn(true);
        when(telegramChannel.isAvailable()).thenReturn(true);
        when(emailChannel.validateSubscriber(subscriber)).thenReturn(true);
        when(telegramChannel.validateSubscriber(subscriber)).thenReturn(true);
        
        NotificationResult emailResult = NotificationResult.success(ChannelType.EMAIL, "email123", "test@example.com");
        NotificationResult telegramResult = NotificationResult.success(ChannelType.TELEGRAM, "tg123", "123456");
        
        when(emailChannel.sendNotification(subscriber, message)).thenReturn(emailResult);
        when(telegramChannel.sendNotification(subscriber, message)).thenReturn(telegramResult);
        
        // When
        List<NotificationResult> results = notificationService.sendNotification(subscriber, message);
        
        // Then
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(NotificationResult::isSuccess));
        verify(emailChannel).sendNotification(subscriber, message);
        verify(telegramChannel).sendNotification(subscriber, message);
    }
    
    @Test
    void shouldSkipUnavailableChannels() {
        // Given
        NotificationSubscriber subscriber = NotificationSubscriber.builder()
                .id(1L)
                .email("test@example.com")
                .enabledChannels(Set.of(ChannelType.EMAIL))
                .build();
        
        NotificationMessage message = NotificationMessage.builder()
                .title("Test")
                .content("Test message")
                .type(NotificationMessage.MessageType.ALERT)
                .build();
        
        when(emailChannel.isAvailable()).thenReturn(false);
        
        // When
        List<NotificationResult> results = notificationService.sendNotification(subscriber, message);
        
        // Then
        assertEquals(1, results.size());
        assertFalse(results.get(0).isSuccess());
        assertEquals("Channel not configured", results.get(0).getErrorMessage());
    }
    
    @Test
    void shouldTestChannelSuccessfully() {
        // Given
        when(emailChannel.isAvailable()).thenReturn(true);
        when(emailChannel.sendNotification(any(), any())).thenReturn(
                NotificationResult.success(ChannelType.EMAIL, "test123", "test@example.com"));
        
        // When
        NotificationResult result = notificationService.testChannel(ChannelType.EMAIL, "test@example.com");
        
        // Then
        assertTrue(result.isSuccess());
        assertEquals(ChannelType.EMAIL, result.getChannelType());
    }
}