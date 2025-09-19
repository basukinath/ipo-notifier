package com.ipodigest.notifier.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ipodigest.notifier.model.IpoEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebSocketService {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;
    
    public void broadcastIpoUpdate(IpoEvent ipo) {
        try {
            Map<String, Object> message = Map.of(
                "type", "IPO_UPDATE",
                "data", ipo,
                "timestamp", System.currentTimeMillis()
            );
            messagingTemplate.convertAndSend("/topic/ipo-updates", message);
            log.debug("Broadcasted IPO update for: {}", ipo.getCompanyName());
        } catch (Exception e) {
            log.error("Error broadcasting IPO update", e);
        }
    }
    
    public void sendPersonalizedUpdate(String userId, Object data) {
        try {
            messagingTemplate.convertAndSendToUser(userId, "/queue/personal", data);
        } catch (Exception e) {
            log.error("Error sending personalized update to user: {}", userId, e);
        }
    }
    
    public void broadcastSystemAlert(String message, String severity) {
        try {
            Map<String, Object> alert = Map.of(
                "type", "SYSTEM_ALERT",
                "message", message,
                "severity", severity,
                "timestamp", System.currentTimeMillis()
            );
            messagingTemplate.convertAndSend("/topic/alerts", alert);
        } catch (Exception e) {
            log.error("Error broadcasting system alert", e);
        }
    }
}