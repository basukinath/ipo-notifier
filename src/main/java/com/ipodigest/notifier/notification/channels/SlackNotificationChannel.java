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
public class SlackNotificationChannel implements NotificationChannel {
    
    @Value("${app.slack.webhook.url:}")
    private String webhookUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            String slackMessage = formatSlackMessage(message);
            
            Map<String, Object> payload = Map.of(
                "text", message.getTitle(),
                "attachments", new Object[]{
                    Map.of(
                        "color", getColorForMessageType(message.getType()),
                        "text", slackMessage,
                        "mrkdwn_in", new String[]{"text"}
                    )
                }
            );
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(webhookUrl, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                return NotificationResult.success(ChannelType.SLACK, "slack_msg", subscriber.getSlackUserId());
            } else {
                return NotificationResult.failure(ChannelType.SLACK, "HTTP " + response.getStatusCode(), subscriber.getSlackUserId());
            }
            
        } catch (Exception e) {
            log.error("Failed to send Slack notification: {}", e.getMessage());
            return NotificationResult.failure(ChannelType.SLACK, e.getMessage(), subscriber.getSlackUserId());
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.SLACK;
    }
    
    @Override
    public boolean isAvailable() {
        return webhookUrl != null && !webhookUrl.isEmpty();
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        return subscriber.getSlackUserId() != null && !subscriber.getSlackUserId().isEmpty();
    }
    
    private String formatSlackMessage(NotificationMessage message) {
        StringBuilder slack = new StringBuilder();
        slack.append(message.getContent());
        
        if (message.getType() == NotificationMessage.MessageType.DIGEST) {
            slack.append("\n\n:chart_with_upwards_trend: *IPO Notifier*");
        } else if (message.getType() == NotificationMessage.MessageType.ALERT) {
            slack.append("\n\n:warning: *Alert*");
        }
        
        return slack.toString();
    }
    
    private String getColorForMessageType(NotificationMessage.MessageType type) {
        return switch (type) {
            case ALERT -> "danger";
            case DIGEST -> "good";
            case VERIFICATION -> "warning";
            default -> "#36a64f";
        };
    }
}