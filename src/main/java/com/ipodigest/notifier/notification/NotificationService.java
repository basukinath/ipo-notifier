package com.ipodigest.notifier.notification;

import java.util.List;
import java.util.concurrent.CompletableFuture;


public interface NotificationService {
    

    List<NotificationResult> sendNotification(NotificationSubscriber subscriber, NotificationMessage message);
    

    CompletableFuture<List<NotificationResult>> sendBulkNotifications(
            List<NotificationSubscriber> subscribers, 
            NotificationMessage message
    );
    

    NotificationResult sendNotificationViaChannel(
            NotificationSubscriber subscriber, 
            NotificationMessage message, 
            ChannelType channelType
    );
    

    void registerChannel(NotificationChannel channel);
    

    List<ChannelType> getAvailableChannels();
    

    NotificationResult testChannel(ChannelType channelType, String recipient);
}