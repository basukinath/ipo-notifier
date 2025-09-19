package com.ipodigest.notifier.service;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoNewsArticle;
import com.ipodigest.notifier.notification.NotificationResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;


public interface TopicNotificationService {
    

    CompletableFuture<List<NotificationResult>> sendIpoTopicNotification(
            Long ipoEventId, 
            String title, 
            String content,
            List<IpoNewsArticle> relatedNews
    );
    

    CompletableFuture<List<NotificationResult>> sendDailyIpoUpdates(Long ipoEventId);
    

    CompletableFuture<List<NotificationResult>> sendBreakingNews(
            Long ipoEventId, 
            String newsTitle, 
            String newsContent,
            String newsUrl
    );
    

    CompletableFuture<List<NotificationResult>> sendPriceBandUpdate(
            Long ipoEventId,
            String oldPriceBand,
            String newPriceBand
    );
    

    NotificationResult sendSubscriptionConfirmation(Long subscriberId, IpoEvent ipoEvent);
    

    String createIpoTopicChannel(IpoEvent ipoEvent);
    

    String getTopicChannelLink(Long ipoEventId);
}