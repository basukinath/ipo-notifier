package com.ipodigest.notifier.notification.impl;

import com.ipodigest.notifier.notification.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    
    private final Map<ChannelType, NotificationChannel> channels = new HashMap<>();
    
    public NotificationServiceImpl(List<NotificationChannel> notificationChannels) {
        notificationChannels.forEach(this::registerChannel);
    }
    
    @Override
    public List<NotificationResult> sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        List<NotificationResult> results = new ArrayList<>();
        
        for (ChannelType channelType : subscriber.getEnabledChannels()) {
            NotificationResult result = sendNotificationViaChannel(subscriber, message, channelType);
            results.add(result);
        }
        
        return results;
    }
    
    @Override
    @Async("notificationTaskExecutor")
    public CompletableFuture<List<NotificationResult>> sendBulkNotifications(
            List<NotificationSubscriber> subscribers, 
            NotificationMessage message) {
        
        List<NotificationResult> allResults = subscribers.parallelStream()
                .flatMap(subscriber -> sendNotification(subscriber, message).stream())
                .collect(Collectors.toList());
        
        return CompletableFuture.completedFuture(allResults);
    }
    
    @Override
    public NotificationResult sendNotificationViaChannel(
            NotificationSubscriber subscriber, 
            NotificationMessage message, 
            ChannelType channelType) {
        
        NotificationChannel channel = channels.get(channelType);
        
        if (channel == null) {
            log.warn("Channel not available: {}", channelType);
            return NotificationResult.failure(channelType, "Channel not available", 
                    subscriber.getId().toString());
        }
        
        if (!channel.isAvailable()) {
            log.warn("Channel not configured: {}", channelType);
            return NotificationResult.failure(channelType, "Channel not configured", 
                    subscriber.getId().toString());
        }
        
        if (!channel.validateSubscriber(subscriber)) {
            log.warn("Invalid subscriber data for channel {}: {}", channelType, subscriber.getId());
            return NotificationResult.failure(channelType, "Invalid subscriber data", 
                    subscriber.getId().toString());
        }
        
        try {
            return channel.sendNotification(subscriber, message);
        } catch (Exception e) {
            log.error("Error sending notification via {}: {}", channelType, e.getMessage(), e);
            return NotificationResult.failure(channelType, e.getMessage(), 
                    subscriber.getId().toString());
        }
    }
    
    @Override
    public void registerChannel(NotificationChannel channel) {
        channels.put(channel.getChannelType(), channel);
        log.info("Registered notification channel: {}", channel.getChannelType());
    }
    
    @Override
    public List<ChannelType> getAvailableChannels() {
        return channels.values().stream()
                .filter(NotificationChannel::isAvailable)
                .map(NotificationChannel::getChannelType)
                .collect(Collectors.toList());
    }
    
    @Override
    public NotificationResult testChannel(ChannelType channelType, String recipient) {
        NotificationChannel channel = channels.get(channelType);
        
        if (channel == null || !channel.isAvailable()) {
            return NotificationResult.failure(channelType, "Channel not available", recipient);
        }
        
        NotificationSubscriber testSubscriber = createTestSubscriber(channelType, recipient);
        NotificationMessage testMessage = NotificationMessage.builder()
                .title("Test Notification")
                .content("This is a test notification from IPO Notifier")
                .type(NotificationMessage.MessageType.ALERT)
                .build();
        
        return channel.sendNotification(testSubscriber, testMessage);
    }
    
    private NotificationSubscriber createTestSubscriber(ChannelType channelType, String recipient) {
        NotificationSubscriber.NotificationSubscriberBuilder builder = NotificationSubscriber.builder()
                .id(0L)
                .enabledChannels(Set.of(channelType));
        
        switch (channelType) {
            case EMAIL -> builder.email(recipient);
            case TELEGRAM -> builder.telegramChatId(recipient);
            case WHATSAPP -> builder.whatsappNumber(recipient);
            case SLACK -> builder.slackUserId(recipient);
            case DISCORD -> builder.discordUserId(recipient);
            case SMS -> builder.phoneNumber(recipient);
            case WEBHOOK -> builder.webhookUrl(recipient);
        }
        
        return builder.build();
    }
}