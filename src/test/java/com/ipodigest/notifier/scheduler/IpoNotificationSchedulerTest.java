package com.ipodigest.notifier.scheduler;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.service.IpoLifecycleService;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import com.ipodigest.notifier.service.TopicNotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpoNotificationSchedulerTest {

    @Mock
    private IpoSubscriptionService ipoSubscriptionService;
    
    @Mock
    private TopicNotificationService topicNotificationService;
    
    @Mock
    private IpoLifecycleService ipoLifecycleService;
    
    @InjectMocks
    private IpoNotificationScheduler scheduler;
    
    private IpoSubscription subscription1;
    private IpoSubscription subscription2;
    
    @BeforeEach
    void setUp() {
        IpoEvent ipoEvent1 = IpoEvent.builder().id(1L).companyName("Company 1").build();
        IpoEvent ipoEvent2 = IpoEvent.builder().id(2L).companyName("Company 2").build();
        
        subscription1 = IpoSubscription.builder()
                .id(1L)
                .ipoEvent(ipoEvent1)
                .subscriber(Subscriber.builder().id(1L).build())
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
        
        subscription2 = IpoSubscription.builder()
                .id(2L)
                .ipoEvent(ipoEvent2)
                .subscriber(Subscriber.builder().id(2L).build())
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
    }
    
    @Test
    void shouldSendDailyIpoUpdates() {
        // Given
        List<IpoSubscription> subscriptions = List.of(subscription1, subscription2);
        when(ipoSubscriptionService.getSubscriptionsForDailyNotification())
                .thenReturn(subscriptions);
        
        when(topicNotificationService.sendDailyIpoUpdates(1L))
                .thenReturn(CompletableFuture.completedFuture(List.of()));
        when(topicNotificationService.sendDailyIpoUpdates(2L))
                .thenReturn(CompletableFuture.completedFuture(List.of()));
        
        // When
        scheduler.sendDailyIpoUpdates();
        
        // Then
        verify(ipoSubscriptionService).getSubscriptionsForDailyNotification();
        verify(topicNotificationService).sendDailyIpoUpdates(1L);
        verify(topicNotificationService).sendDailyIpoUpdates(2L);
    }
    
    @Test
    void shouldHandleExceptionInDailyUpdates() {
        // Given
        List<IpoSubscription> subscriptions = List.of(subscription1);
        when(ipoSubscriptionService.getSubscriptionsForDailyNotification())
                .thenReturn(subscriptions);
        
        when(topicNotificationService.sendDailyIpoUpdates(1L))
                .thenThrow(new RuntimeException("Notification failed"));
        
        // When
        scheduler.sendDailyIpoUpdates();
        
        // Then
        verify(topicNotificationService).sendDailyIpoUpdates(1L);
        // Should not throw exception, just log it
    }
    
    @Test
    void shouldProcessListedIpos() {
        // When
        scheduler.processListedIpos();
        
        // Then
        verify(ipoLifecycleService).processNewlyListedIpos();
    }
    
    @Test
    void shouldGroupSubscriptionsByIpoId() {
        // Given
        IpoEvent sameIpo = IpoEvent.builder().id(1L).companyName("Same Company").build();
        
        IpoSubscription sub1 = IpoSubscription.builder()
                .id(1L)
                .ipoEvent(sameIpo)
                .subscriber(Subscriber.builder().id(1L).build())
                .build();
        
        IpoSubscription sub2 = IpoSubscription.builder()
                .id(2L)
                .ipoEvent(sameIpo)
                .subscriber(Subscriber.builder().id(2L).build())
                .build();
        
        List<IpoSubscription> subscriptions = List.of(sub1, sub2);
        when(ipoSubscriptionService.getSubscriptionsForDailyNotification())
                .thenReturn(subscriptions);
        
        when(topicNotificationService.sendDailyIpoUpdates(1L))
                .thenReturn(CompletableFuture.completedFuture(List.of()));
        
        // When
        scheduler.sendDailyIpoUpdates();
        
        // Then
        verify(topicNotificationService, times(1)).sendDailyIpoUpdates(1L);
        // Should only call once for the same IPO, even with multiple subscribers
    }
}