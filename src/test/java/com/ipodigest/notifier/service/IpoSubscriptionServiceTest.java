package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.IpoSubscriptionRepository;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.service.impl.IpoSubscriptionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpoSubscriptionServiceTest {

    @Mock
    private IpoSubscriptionRepository ipoSubscriptionRepository;
    
    @Mock
    private SubscriberRepository subscriberRepository;
    
    @Mock
    private IpoEventRepository ipoEventRepository;
    
    @InjectMocks
    private IpoSubscriptionServiceImpl ipoSubscriptionService;
    
    private Subscriber subscriber;
    private IpoEvent ipoEvent;
    
    @BeforeEach
    void setUp() {
        subscriber = Subscriber.builder()
                .id(1L)
                .email("test@example.com")
                .verified(true)
                .unsubscribed(false)
                .build();
        
        ipoEvent = IpoEvent.builder()
                .id(1L)
                .companyName("Test Company")
                .status(IpoEvent.IpoStatus.UPCOMING)
                .build();
    }
    
    @Test
    void shouldCreateNewSubscription() {
        // Given
        when(subscriberRepository.findById(1L)).thenReturn(Optional.of(subscriber));
        when(ipoEventRepository.findById(1L)).thenReturn(Optional.of(ipoEvent));
        when(ipoSubscriptionRepository.findBySubscriberIdAndIpoEventId(1L, 1L))
                .thenReturn(Optional.empty());
        
        IpoSubscription savedSubscription = IpoSubscription.builder()
                .id(1L)
                .subscriber(subscriber)
                .ipoEvent(ipoEvent)
                .frequency(IpoSubscription.NotificationFrequency.DAILY)
                .active(true)
                .build();
        
        when(ipoSubscriptionRepository.save(any(IpoSubscription.class))).thenReturn(savedSubscription);
        
        // When
        IpoSubscription result = ipoSubscriptionService.subscribeToIpo(1L, 1L, 
                IpoSubscription.NotificationFrequency.DAILY);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertTrue(result.getActive());
        assertEquals(IpoSubscription.NotificationFrequency.DAILY, result.getFrequency());
        verify(ipoSubscriptionRepository).save(any(IpoSubscription.class));
    }
    
    @Test
    void shouldUpdateExistingSubscription() {
        // Given
        IpoSubscription existingSubscription = IpoSubscription.builder()
                .id(1L)
                .subscriber(subscriber)
                .ipoEvent(ipoEvent)
                .frequency(IpoSubscription.NotificationFrequency.WEEKLY)
                .active(false)
                .build();
        
        when(subscriberRepository.findById(1L)).thenReturn(Optional.of(subscriber));
        when(ipoEventRepository.findById(1L)).thenReturn(Optional.of(ipoEvent));
        when(ipoSubscriptionRepository.findBySubscriberIdAndIpoEventId(1L, 1L))
                .thenReturn(Optional.of(existingSubscription));
        when(ipoSubscriptionRepository.save(existingSubscription)).thenReturn(existingSubscription);
        
        // When
        IpoSubscription result = ipoSubscriptionService.subscribeToIpo(1L, 1L, 
                IpoSubscription.NotificationFrequency.DAILY);
        
        // Then
        assertTrue(result.getActive());
        assertEquals(IpoSubscription.NotificationFrequency.DAILY, result.getFrequency());
        verify(ipoSubscriptionRepository).save(existingSubscription);
    }
    
    @Test
    void shouldThrowExceptionForListedIpo() {
        // Given
        ipoEvent.setStatus(IpoEvent.IpoStatus.LISTED);
        when(subscriberRepository.findById(1L)).thenReturn(Optional.of(subscriber));
        when(ipoEventRepository.findById(1L)).thenReturn(Optional.of(ipoEvent));
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
                ipoSubscriptionService.subscribeToIpo(1L, 1L, IpoSubscription.NotificationFrequency.DAILY));
    }
    
    @Test
    void shouldUnsubscribeFromIpo() {
        // Given
        IpoSubscription subscription = IpoSubscription.builder()
                .id(1L)
                .active(true)
                .build();
        
        when(ipoSubscriptionRepository.findBySubscriberIdAndIpoEventId(1L, 1L))
                .thenReturn(Optional.of(subscription));
        
        // When
        ipoSubscriptionService.unsubscribeFromIpo(1L, 1L);
        
        // Then
        assertFalse(subscription.getActive());
        verify(ipoSubscriptionRepository).save(subscription);
    }
    
    @Test
    void shouldGetActiveSubscriptions() {
        // Given
        List<IpoSubscription> subscriptions = List.of(
                IpoSubscription.builder().id(1L).active(true).build(),
                IpoSubscription.builder().id(2L).active(true).build()
        );
        
        when(ipoSubscriptionRepository.findBySubscriberIdAndActiveTrue(1L))
                .thenReturn(subscriptions);
        
        // When
        List<IpoSubscription> result = ipoSubscriptionService.getActiveSubscriptions(1L);
        
        // Then
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(IpoSubscription::getActive));
    }
}