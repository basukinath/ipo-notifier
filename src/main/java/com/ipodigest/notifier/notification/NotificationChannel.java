package com.ipodigest.notifier.notification;


public interface NotificationChannel {
    

    NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message);
    

    ChannelType getChannelType();
    

    boolean isAvailable();
    

    boolean validateSubscriber(NotificationSubscriber subscriber);
}