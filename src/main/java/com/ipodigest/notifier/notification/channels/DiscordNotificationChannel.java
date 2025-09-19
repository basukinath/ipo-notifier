package com.ipodigest.notifier.notification.channels;

import com.ipodigest.notifier.notification.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
@Slf4j
public class DiscordNotificationChannel implements NotificationChannel {
    
    @Value("${app.discord.webhook.url:}")
    private String webhookUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            String discordMessage = formatDiscordMessage(message);
            
            Map<String, Object> payload = Map.of(
                "content", discordMessage,
                "embeds", new Object[]{
                    Map.of(
                        "title", message.getTitle(),
                        "description", message.getContent(),
                        "color", getColorForMessageType(message.getType()),
                        "timestamp", java.time.Instant.now().toString()
                    )
                }
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return NotificationResult.success(ChannelType.DISCORD, "discord_msg", subscriber.getDiscordUserId());
            } else {
                return NotificationResult.failure(ChannelType.DISCORD, "HTTP " + response.getStatusCode(), subscriber.getDiscordUserId());
            }
            
        } catch (Exception e) {
            log.error("Failed to send Discord notification: {}", e.getMessage());
            return NotificationResult.failure(ChannelType.DISCORD, e.getMessage(), subscriber.getDiscordUserId());
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.DISCORD;
    }
    
    @Override
    public boolean isAvailable() {
        return webhookUrl != null && !webhookUrl.isEmpty();
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        return subscriber.getDiscordUserId() != null && !subscriber.getDiscordUserId().isEmpty();
    }
    
    private String formatDiscordMessage(NotificationMessage message) {
        StringBuilder discord = new StringBuilder();
        
        if (message.getType() == NotificationMessage.MessageType.DIGEST) {
            discord.append("📈 **IPO Digest Update**\n\n");
        } else if (message.getType() == NotificationMessage.MessageType.ALERT) {
            discord.append("🚨 **IPO Alert**\n\n");
        }
        
        return discord.toString();
    }
    
    private int getColorForMessageType(NotificationMessage.MessageType type) {
        return switch (type) {
            case ALERT -> 0xFF0000; // Red
            case DIGEST -> 0x00FF00; // Green
            case VERIFICATION -> 0xFFFF00; // Yellow
            default -> 0x0099FF; // Blue
        };
    }
}