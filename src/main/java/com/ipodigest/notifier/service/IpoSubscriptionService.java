package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.model.Subscriber;
import com.ipodigest.notifier.model.IpoEvent;

import java.util.List;


public interface IpoSubscriptionService {
    

    IpoSubscription subscribeToIpo(Long subscriberId, Long ipoEventId, 
                                  IpoSubscription.NotificationFrequency frequency);
    

    void unsubscribeFromIpo(Long subscriberId, Long ipoEventId);
    

    List<IpoSubscription> getActiveSubscriptions(Long subscriberId);
    

    List<IpoSubscription> getSubscribersForIpo(Long ipoEventId);
    

    List<IpoSubscription> getSubscriptionsForDailyNotification();
    

    void updateLastNotificationSent(Long subscriptionId);
    

    List<IpoEvent> getPopularIpos(int limit);
}