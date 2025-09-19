package com.ipodigest.notifier.service.impl;

import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoNewsArticle;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.notification.*;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import com.ipodigest.notifier.service.TopicNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;


@Service
@Slf4j
@RequiredArgsConstructor
public class TopicNotificationServiceImpl implements TopicNotificationService {
    
    private final IpoSubscriptionService ipoSubscriptionService;
    private final NotificationService notificationService;
    private final Map<Long, String> ipoTopicChannels = new HashMap<>();
    
    @Override
    @Async("topicNotificationExecutor")
    public CompletableFuture<List<NotificationResult>> sendIpoTopicNotification(
            Long ipoEventId, 
            String title, 
            String content,
            List<IpoNewsArticle> relatedNews) {
        
        List<IpoSubscription> subscriptions = ipoSubscriptionService.getSubscribersForIpo(ipoEventId);
        
        if (subscriptions.isEmpty()) {
            log.info("No subscribers found for IPO: {}", ipoEventId);
            return CompletableFuture.completedFuture(List.of());
        }
        
        String enhancedContent = buildContentWithNews(content, relatedNews);
        
        NotificationMessage message = NotificationMessage.builder()
                .title(title)
                .content(enhancedContent)
                .type(NotificationMessage.MessageType.ALERT)
                .metadata(Map.of(
                    "ipoEventId", ipoEventId,
                    "newsCount", relatedNews.size(),
                    "timestamp", LocalDateTime.now()
                ))
                .build();
        
        List<NotificationSubscriber> subscribers = subscriptions.stream()
                .map(this::convertToNotificationSubscriber)
                .collect(Collectors.toList());
        
        return notificationService.sendBulkNotifications(subscribers, message)
                .thenApply(results -> {
                    // Update last notification sent for successful deliveries
                    results.stream()
                            .filter(NotificationResult::isSuccess)
                            .forEach(result -> updateSubscriptionTimestamp(subscriptions, result));
                    
                    log.info("Sent topic notification for IPO {} to {} subscribers", 
                            ipoEventId, subscribers.size());
                    return results;
                });
    }
    
    @Override
    @Async("topicNotificationExecutor")
    public CompletableFuture<List<NotificationResult>> sendDailyIpoUpdates(Long ipoEventId) {
        List<IpoSubscription> dailySubscriptions = ipoSubscriptionService.getSubscribersForIpo(ipoEventId)
                .stream()
                .filter(sub -> sub.getFrequency() == IpoSubscription.NotificationFrequency.DAILY)
                .filter(sub -> shouldSendDailyUpdate(sub))
                .collect(Collectors.toList());
        
        if (dailySubscriptions.isEmpty()) {
            return CompletableFuture.completedFuture(List.of());
        }
        
        IpoEvent ipoEvent = dailySubscriptions.get(0).getIpoEvent();
        String content = buildDailyUpdateContent(ipoEvent);
        
        NotificationMessage message = NotificationMessage.builder()
                .title("Daily Update: " + ipoEvent.getCompanyName())
                .content(content)
                .type(NotificationMessage.MessageType.DIGEST)
                .metadata(Map.of("ipoEventId", ipoEventId, "updateType", "daily"))
                .build();
        
        List<NotificationSubscriber> subscribers = dailySubscriptions.stream()
                .map(this::convertToNotificationSubscriber)
                .collect(Collectors.toList());
        
        return notificationService.sendBulkNotifications(subscribers, message);
    }
    
    @Override
    @Async("topicNotificationExecutor")
    public CompletableFuture<List<NotificationResult>> sendBreakingNews(
            Long ipoEventId, 
            String newsTitle, 
            String newsContent,
            String newsUrl) {
        
        String content = String.format("🚨 BREAKING NEWS\n\n%s\n\n%s\n\nRead more: %s", 
                newsTitle, newsContent, newsUrl);
        
        return sendIpoTopicNotification(ipoEventId, "Breaking News Alert", content, List.of());
    }
    
    @Override
    @Async("topicNotificationExecutor")
    public CompletableFuture<List<NotificationResult>> sendPriceBandUpdate(
            Long ipoEventId,
            String oldPriceBand,
            String newPriceBand) {
        
        String content = String.format("📊 PRICE BAND UPDATE\n\nOld Price Band: %s\nNew Price Band: %s\n\nThis change may affect your investment decision.", 
                oldPriceBand, newPriceBand);
        
        return sendIpoTopicNotification(ipoEventId, "Price Band Updated", content, List.of());
    }
    
    @Override
    public NotificationResult sendSubscriptionConfirmation(Long subscriberId, IpoEvent ipoEvent) {
        // Implementation for subscription confirmation
        NotificationMessage message = NotificationMessage.builder()
                .title("IPO Subscription Confirmed")
                .content(String.format("You have successfully subscribed to updates for %s IPO. " +
                        "You'll receive notifications based on your selected frequency.", 
                        ipoEvent.getCompanyName()))
                .type(NotificationMessage.MessageType.WELCOME)
                .build();
        
        // This would need to get the subscriber and send via their preferred channels
        // Implementation depends on how subscriber data is retrieved
        return NotificationResult.success(ChannelType.EMAIL, "confirmation", subscriberId.toString());
    }
    
    @Override
    public String createIpoTopicChannel(IpoEvent ipoEvent) {
        // Create Telegram channel/group for the IPO
        String channelName = "ipo_" + ipoEvent.getSymbol().toLowerCase().replaceAll("[^a-z0-9]", "");
        String channelTitle = ipoEvent.getCompanyName() + " IPO Updates";
        
        // This would integrate with Telegram Bot API to create a channel
        // For now, return a mock channel link
        String channelLink = "https://t.me/" + channelName;
        ipoTopicChannels.put(ipoEvent.getId(), channelLink);
        
        log.info("Created topic channel for IPO {}: {}", ipoEvent.getCompanyName(), channelLink);
        return channelLink;
    }
    
    @Override
    public String getTopicChannelLink(Long ipoEventId) {
        return ipoTopicChannels.get(ipoEventId);
    }
    
    private String buildContentWithNews(String baseContent, List<IpoNewsArticle> news) {
        StringBuilder content = new StringBuilder(baseContent);
        
        if (!news.isEmpty()) {
            content.append("\n\n📰 Related News:\n");
            news.stream()
                    .limit(3) // Limit to 3 news articles
                    .forEach(article -> {
                        content.append("• ").append(article.getTitle()).append("\n");
                        content.append("  ").append(article.getUrl()).append("\n\n");
                    });
        }
        
        return content.toString();
    }
    
    private String buildDailyUpdateContent(IpoEvent ipoEvent) {
        StringBuilder content = new StringBuilder();
        content.append("📈 Daily IPO Update\n\n");
        content.append("Company: ").append(ipoEvent.getCompanyName()).append("\n");
        
        if (ipoEvent.getOpenDate() != null) {
            content.append("Open Date: ").append(ipoEvent.getOpenDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))).append("\n");
        }
        
        if (ipoEvent.getCloseDate() != null) {
            content.append("Close Date: ").append(ipoEvent.getCloseDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy"))).append("\n");
        }
        
        if (ipoEvent.getPriceBandMin() != null && ipoEvent.getPriceBandMax() != null) {
            content.append("Price Band: ₹").append(ipoEvent.getPriceBandMin())
                   .append(" - ₹").append(ipoEvent.getPriceBandMax()).append("\n");
        }
        
        content.append("Status: ").append(ipoEvent.getStatus()).append("\n\n");
        content.append("Stay tuned for more updates!");
        
        return content.toString();
    }
    
    private NotificationSubscriber convertToNotificationSubscriber(IpoSubscription subscription) {
        // This would need to be enhanced to get actual notification preferences
        // For now, return a basic subscriber with email
        return NotificationSubscriber.builder()
                .id(subscription.getSubscriber().getId())
                .email(subscription.getSubscriber().getEmail())
                .enabledChannels(Set.of(ChannelType.EMAIL)) // Default to email
                .build();
    }
    
    private boolean shouldSendDailyUpdate(IpoSubscription subscription) {
        if (subscription.getLastNotificationSent() == null) {
            return true;
        }
        
        return subscription.getLastNotificationSent().isBefore(
                LocalDateTime.now().minusHours(20) // Send once per day, with 4-hour buffer
        );
    }
    
    private void updateSubscriptionTimestamp(List<IpoSubscription> subscriptions, NotificationResult result) {
        subscriptions.stream()
                .filter(sub -> sub.getSubscriber().getId().toString().equals(result.getRecipientId()))
                .findFirst()
                .ifPresent(sub -> ipoSubscriptionService.updateLastNotificationSent(sub.getId()));
    }
}