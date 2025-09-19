package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.repository.IpoEventRepository;
import com.ipodigest.notifier.repository.IpoSubscriptionRepository;
import com.ipodigest.notifier.repository.SubscriberRepository;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class IpoSubscriptionServiceImpl implements IpoSubscriptionService {
    
    private final IpoSubscriptionRepository ipoSubscriptionRepository;
    private final SubscriberRepository subscriberRepository;
    private final IpoEventRepository ipoEventRepository;
    
    @Override
    @Transactional
    public IpoSubscription subscribeToIpo(Long subscriberId, Long ipoEventId, 
                                         IpoSubscription.NotificationFrequency frequency) {
        
        Subscriber subscriber = subscriberRepository.findById(subscriberId)
                .orElseThrow(() -> new IllegalArgumentException("Subscriber not found: " + subscriberId));
        
        IpoEvent ipoEvent = ipoEventRepository.findById(ipoEventId)
                .orElseThrow(() -> new IllegalArgumentException("IPO not found: " + ipoEventId));
        
        if (ipoEvent.isListed()) {
            throw new IllegalArgumentException("Cannot subscribe to already listed IPO");
        }
        
        // Check if subscription already exists
        return ipoSubscriptionRepository.findBySubscriberIdAndIpoEventId(subscriberId, ipoEventId)
                .map(existing -> {
                    existing.setActive(true);
                    existing.setFrequency(frequency);
                    return ipoSubscriptionRepository.save(existing);
                })
                .orElseGet(() -> {
                    IpoSubscription newSubscription = IpoSubscription.builder()
                            .subscriber(subscriber)
                            .ipoEvent(ipoEvent)
                            .frequency(frequency)
                            .active(true)
                            .build();
                    return ipoSubscriptionRepository.save(newSubscription);
                });
    }
    
    @Override
    @Transactional
    public void unsubscribeFromIpo(Long subscriberId, Long ipoEventId) {
        ipoSubscriptionRepository.findBySubscriberIdAndIpoEventId(subscriberId, ipoEventId)
                .ifPresent(subscription -> {
                    subscription.setActive(false);
                    ipoSubscriptionRepository.save(subscription);
                });
    }
    
    @Override
    public List<IpoSubscription> getActiveSubscriptions(Long subscriberId) {
        return ipoSubscriptionRepository.findBySubscriberIdAndActiveTrue(subscriberId);
    }
    
    @Override
    public List<IpoSubscription> getSubscribersForIpo(Long ipoEventId) {
        return ipoSubscriptionRepository.findByIpoEventIdAndActiveTrue(ipoEventId);
    }
    
    @Override
    public List<IpoSubscription> getSubscriptionsForDailyNotification() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(20);
        return ipoSubscriptionRepository.findSubscriptionsForDailyNotification(cutoffTime);
    }
    
    @Override
    @Transactional
    public void updateLastNotificationSent(Long subscriptionId) {
        ipoSubscriptionRepository.findById(subscriptionId)
                .ifPresent(subscription -> {
                    subscription.setLastNotificationSent(LocalDateTime.now());
                    ipoSubscriptionRepository.save(subscription);
                });
    }
    
    @Override
    public List<IpoEvent> getPopularIpos(int limit) {
        return ipoSubscriptionRepository.findPopularIposBySubscriptionCount()
                .stream()
                .limit(limit)
                .map(result -> (IpoEvent) result[0])
                .collect(Collectors.toList());
    }
}