package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.dto.NotificationSubscriptionRequest;
import com.ipodigest.notifier.model.IpoEvent;
import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.notification.ChannelType;
import com.ipodigest.notifier.notification.NotificationResult;

import jakarta.validation.Valid;
import com.ipodigest.notifier.service.IpoLifecycleService;
import com.ipodigest.notifier.service.IpoSubscriptionService;
import com.ipodigest.notifier.service.NotificationService;
import com.ipodigest.notifier.service.TopicNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Slf4j
public class NotificationController {
    
    private final NotificationService notificationService;
    private final TopicNotificationService topicNotificationService;
    private final IpoSubscriptionService ipoSubscriptionService;
    private final IpoLifecycleService ipoLifecycleService;
    
    @PostMapping("/ipo/{ipoId}/subscribe")
    public ResponseEntity<?> subscribeToIpo(
            @PathVariable Long ipoId,
            @Valid @RequestBody NotificationSubscriptionRequest request) {
        
        try {
            IpoSubscription subscription = ipoSubscriptionService.subscribeToIpo(
                request.getSubscriberId(), ipoId, request.getFrequency());
            
            return ResponseEntity.ok(Map.of(
                "message", "Successfully subscribed to IPO notifications",
                "subscriptionId", subscription.getId(),
                "topicChannel", topicNotificationService.getTopicChannelLink(ipoId)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @DeleteMapping("/ipo/{ipoId}/unsubscribe")
    public ResponseEntity<?> unsubscribeFromIpo(
            @PathVariable Long ipoId,
            @RequestParam Long subscriberId) {
        
        try {
            ipoSubscriptionService.unsubscribeFromIpo(subscriberId, ipoId);
            return ResponseEntity.ok(Map.of("message", "Successfully unsubscribed from IPO notifications"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/ipo/{ipoId}/notify")
    public ResponseEntity<?> sendIpoNotification(
            @PathVariable Long ipoId,
            @RequestParam String title,
            @RequestParam String content) {
        
        try {
            CompletableFuture<List<NotificationResult>> future = 
                topicNotificationService.sendIpoTopicNotification(ipoId, title, content, List.of());
            
            return ResponseEntity.ok(Map.of(
                "message", "Notification sent to IPO subscribers",
                "ipoId", ipoId
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/ipo/{ipoId}/mark-listed")
    public ResponseEntity<?> markIpoAsListed(
            @PathVariable Long ipoId,
            @RequestParam LocalDate listingDate,
            @RequestParam BigDecimal listingPrice) {
        
        try {
            CompletableFuture<List<NotificationResult>> future = 
                ipoLifecycleService.markIpoAsListed(ipoId, listingDate, listingPrice);
            
            return ResponseEntity.ok(Map.of(
                "message", "IPO marked as listed and final notifications sent",
                "ipoId", ipoId,
                "listingDate", listingDate,
                "listingPrice", listingPrice
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/channels/available")
    public ResponseEntity<List<ChannelType>> getAvailableChannels() {
        return ResponseEntity.ok(notificationService.getAvailableChannels());
    }
    
    @PostMapping("/channels/{channelType}/test")
    public ResponseEntity<?> testChannel(
            @PathVariable ChannelType channelType,
            @RequestParam String recipient) {
        
        try {
            NotificationResult result = notificationService.testChannel(channelType, recipient);
            return ResponseEntity.ok(Map.of(
                "success", result.isSuccess(),
                "channelType", result.getChannelType(),
                "messageId", result.getMessageId(),
                "error", result.getErrorMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @GetMapping("/ipo/{ipoId}/topic-channel")
    public ResponseEntity<?> getTopicChannel(@PathVariable Long ipoId) {
        String channelLink = topicNotificationService.getTopicChannelLink(ipoId);
        
        if (channelLink != null) {
            return ResponseEntity.ok(Map.of("channelLink", channelLink));
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/popular-ipos")
    public ResponseEntity<List<IpoEvent>> getPopularIpos(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ipoSubscriptionService.getPopularIpos(limit));
    }
}