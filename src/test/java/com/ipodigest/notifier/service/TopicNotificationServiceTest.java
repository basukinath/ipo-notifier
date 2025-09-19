package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.notification.NotificationMessage;
import com.ipodigest.notifier.notification.NotificationResult;
import com.ipodigest.notifier.notification.NotificationService;
import com.ipodigest.notifier.service.impl.TopicNotificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TopicNotificationServiceTest {

    @Mock
    private IpoSubscriptionService ipoSubscriptionService;
    
    @Mock
    private NotificationService notificationService;
    
    @InjectMocks
    private TopicNotificationServiceImpl topicNotificationService;
    
    private IpoEvent ipoEvent;
    private IpoSubscription subscription;
    
    @BeforeEach
    void setUp() {
        ipoEvent = IpoEvent.builder()
                .id(1L)
                .companyName("Test Company")
                .symbol("TEST")
                .openDate(LocalDate.now().plusDays(5))
                .closeDate(LocalDate.now().plusDays(7))
                .priceBandMin(BigDecimal.valueOf(100))
                .priceBandMax(BigDecimal.valueOf(120))
                .status(IpoEvent.IpoStatus.UPCOMING)
                .build();
        
        Subscriber subscriber = Subscriber.builder()
                .id(1L)
                .email("test@example.com")
                .build();
        
        subscription = IpoSubscription.builder()
                .id(1L)
                .subscriber(subscriber)
                .ipoEvent(ipoEvent)
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
    }
    
    @Test
    void shouldSendTopicNotificationToSubscribers() {
        // Given
        List<IpoSubscription> subscriptions = List.of(subscription);
        when(ipoSubscriptionService.getSubscribersForIpo(1L)).thenReturn(subscriptions);
        
        List<NotificationResult> mockResults = List.of(
                NotificationResult.success(null, "msg1", "1")
        );
        when(notificationService.sendBulkNotifications(anyList(), any(NotificationMessage.class)))
                .thenReturn(CompletableFuture.completedFuture(mockResults));
        
        // When
        CompletableFuture<List<NotificationResult>> future = topicNotificationService
                .sendIpoTopicNotification(1L, "Test Alert", "Test content", List.of());
        
        // Then
        List<NotificationResult> results = future.join();
        assertEquals(1, results.size());
        assertTrue(results.get(0).isSuccess());
        
        verify(ipoSubscriptionService).getSubscribersForIpo(1L);
        verify(notificationService).sendBulkNotifications(anyList(), any(NotificationMessage.class));
    }
    
    @Test
    void shouldReturnEmptyResultsWhenNoSubscribers() {
        // Given
        when(ipoSubscriptionService.getSubscribersForIpo(1L)).thenReturn(List.of());
        
        // When
        CompletableFuture<List<NotificationResult>> future = topicNotificationService
                .sendIpoTopicNotification(1L, "Test Alert", "Test content", List.of());
        
        // Then
        List<NotificationResult> results = future.join();
        assertTrue(results.isEmpty());
        
        verify(notificationService, never()).sendBulkNotifications(anyList(), any());
    }
    
    @Test
    void shouldSendDailyUpdatesForDailySubscriptions() {
        // Given
        subscription.setFrequency(IpoSubscription.NotificationFrequency.DAILY);
        subscription.setLastNotificationSent(null); // Never sent before
        
        List<IpoSubscription> subscriptions = List.of(subscription);
        when(ipoSubscriptionService.getSubscribersForIpo(1L)).thenReturn(subscriptions);
        
        List<NotificationResult> mockResults = List.of(
                NotificationResult.success(null, "daily1", "1")
        );
        when(notificationService.sendBulkNotifications(anyList(), any(NotificationMessage.class)))
                .thenReturn(CompletableFuture.completedFuture(mockResults));
        
        // When
        CompletableFuture<List<NotificationResult>> future = topicNotificationService
                .sendDailyIpoUpdates(1L);
        
        // Then
        List<NotificationResult> results = future.join();
        assertEquals(1, results.size());
        
        verify(notificationService).sendBulkNotifications(anyList(), any(NotificationMessage.class));
    }
    
    @Test
    void shouldSendBreakingNewsAlert() {
        // Given
        List<IpoSubscription> subscriptions = List.of(subscription);
        when(ipoSubscriptionService.getSubscribersForIpo(1L)).thenReturn(subscriptions);
        
        List<NotificationResult> mockResults = List.of(
                NotificationResult.success(null, "news1", "1")
        );
        when(notificationService.sendBulkNotifications(anyList(), any(NotificationMessage.class)))
                .thenReturn(CompletableFuture.completedFuture(mockResults));
        
        // When
        CompletableFuture<List<NotificationResult>> future = topicNotificationService
                .sendBreakingNews(1L, "Breaking News", "Important update", "https://example.com/news");
        
        // Then
        List<NotificationResult> results = future.join();
        assertEquals(1, results.size());
        
        verify(notificationService).sendBulkNotifications(anyList(), any(NotificationMessage.class));
    }
    
    @Test
    void shouldCreateTopicChannelForIpo() {
        // When
        String channelLink = topicNotificationService.createIpoTopicChannel(ipoEvent);
        
        // Then
        assertNotNull(channelLink);
        assertTrue(channelLink.startsWith("https://t.me/"));
        assertTrue(channelLink.contains("test")); // Symbol in lowercase
        
        // Should be able to retrieve the same link
        String retrievedLink = topicNotificationService.getTopicChannelLink(1L);
        assertEquals(channelLink, retrievedLink);
    }
}