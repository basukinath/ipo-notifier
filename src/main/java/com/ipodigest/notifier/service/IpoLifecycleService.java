package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.notification.NotificationResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CompletableFuture;


public interface IpoLifecycleService {
    

    CompletableFuture<List<NotificationResult>> markIpoAsListed(
            Long ipoEventId, 
            LocalDate listingDate, 
            BigDecimal listingPrice
    );
    

    CompletableFuture<List<NotificationResult>> sendFinalNotification(IpoEvent ipoEvent);
    

    void deactivateIpoSubscriptions(Long ipoEventId);
    

    void processNewlyListedIpos();
    

    List<IpoEvent> getIposNeedingFinalNotification();
}