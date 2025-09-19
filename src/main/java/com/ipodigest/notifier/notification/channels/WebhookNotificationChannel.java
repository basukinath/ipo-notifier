package com.ipodigest.notifier.notification.channels;

import com.ipodigest.notifier.notification.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;

@Component
@Slf4j
public class WebhookNotificationChannel implements NotificationChannel {
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            Map<String, Object> payload = Map.of(
                "title", message.getTitle(),
                "content", message.getContent(),
                "type", message.getType().toString(),
                "timestamp", LocalDateTime.now().toString(),
                "metadata", message.getMetadata() != null ? message.getMetadata() : Map.of()
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                subscriber.getWebhookUrl(), request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return NotificationResult.success(ChannelType.WEBHOOK, "webhook_msg", subscriber.getWebhookUrl());
            } else {
                return NotificationResult.failure(ChannelType.WEBHOOK, "HTTP " + response.getStatusCode(), subscriber.getWebhookUrl());
            }
            
        } catch (Exception e) {
            log.error("Failed to send webhook notification to {}: {}", subscriber.getWebhookUrl(), e.getMessage());
            return NotificationResult.failure(ChannelType.WEBHOOK, e.getMessage(), subscriber.getWebhookUrl());
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.WEBHOOK;
    }
    
    @Override
    public boolean isAvailable() {
        return true; // Always available as it's user-provided URLs
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        String webhookUrl = subscriber.getWebhookUrl();
        return webhookUrl != null && 
               (webhookUrl.startsWith("http://") || webhookUrl.startsWith("https://"));
    }
}