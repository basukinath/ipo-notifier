package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.notification.NotificationResult;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.IpoSubscriptionRepository;
import com.ipodigest.notifier.service.impl.IpoLifecycleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IpoLifecycleServiceTest {

    @Mock
    private IpoEventRepository ipoEventRepository;
    
    @Mock
    private IpoSubscriptionRepository ipoSubscriptionRepository;
    
    @Mock
    private TopicNotificationService topicNotificationService;
    
    @InjectMocks
    private IpoLifecycleServiceImpl ipoLifecycleService;
    
    private IpoEvent ipoEvent;
    
    @BeforeEach
    void setUp() {
        ipoEvent = IpoEvent.builder()
                .id(1L)
                .companyName("Test Company")
                .status(IpoEvent.IpoStatus.CLOSED)
                .priceBandMax(BigDecimal.valueOf(100))
                .finalNotificationSent(false)
                .build();
    }
    
    @Test
    void shouldMarkIpoAsListedAndSendNotifications() {
        // Given
        LocalDate listingDate = LocalDate.now();
        BigDecimal listingPrice = BigDecimal.valueOf(120);
        
        when(ipoEventRepository.findById(1L)).thenReturn(Optional.of(ipoEvent));
        when(ipoEventRepository.save(any(IpoEvent.class))).thenReturn(ipoEvent);
        
        List<NotificationResult> mockResults = List.of(
                NotificationResult.success(null, "msg1", "user1")
        );
        when(topicNotificationService.sendIpoTopicNotification(eq(1L), any(), any(), eq(List.of())))
                .thenReturn(CompletableFuture.completedFuture(mockResults));
        
        // When
        CompletableFuture<List<NotificationResult>> future = ipoLifecycleService
                .markIpoAsListed(1L, listingDate, listingPrice);
        
        // Then
        List<NotificationResult> results = future.join();
        assertEquals(1, results.size());
        
        assertEquals(IpoEvent.IpoStatus.LISTED, ipoEvent.getStatus());
        assertEquals(listingDate, ipoEvent.getListingDate());
        assertEquals(listingPrice, ipoEvent.getListingPrice());
        
        verify(ipoEventRepository).save(ipoEvent);
        verify(topicNotificationService).sendIpoTopicNotification(eq(1L), any(), any(), eq(List.of()));
    }
    
    @Test
    void shouldDeactivateSubscriptionsAfterListing() {
        // Given
        List<IpoSubscription> subscriptions = List.of(
                IpoSubscription.builder().id(1L).active(true).build(),
                IpoSubscription.builder().id(2L).active(true).build()
        );
        
        when(ipoSubscriptionRepository.findByIpoEventIdAndActiveTrue(1L))
                .thenReturn(subscriptions);
        
        // When
        ipoLifecycleService.deactivateIpoSubscriptions(1L);
        
        // Then
        subscriptions.forEach(sub -> assertFalse(sub.getActive()));
        verify(ipoSubscriptionRepository).saveAll(subscriptions);
    }
    
    @Test
    void shouldGetIposNeedingFinalNotification() {
        // Given
        List<IpoEvent> listedIpos = List.of(ipoEvent);
        when(ipoEventRepository.findByStatusAndFinalNotificationSentFalse(IpoEvent.IpoStatus.LISTED))
                .thenReturn(listedIpos);
        
        // When
        List<IpoEvent> result = ipoLifecycleService.getIposNeedingFinalNotification();
        
        // Then
        assertEquals(1, result.size());
        assertEquals(ipoEvent, result.get(0));
    }
    
    @Test
    void shouldThrowExceptionForNonExistentIpo() {
        // Given
        when(ipoEventRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> 
                ipoLifecycleService.markIpoAsListed(999L, LocalDate.now(), BigDecimal.valueOf(100)));
    }
}