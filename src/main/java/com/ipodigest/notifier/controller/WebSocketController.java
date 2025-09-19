package com.ipodigest.notifier.controller;

import com.ipodigest.notifier.service.WebSocketService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class WebSocketController {
    
    private final WebSocketService webSocketService;
    
    @MessageMapping("/subscribe")
    @SendToUser("/queue/personal")
    public Map<String, Object> subscribe(Map<String, Object> message, Principal principal) {
        log.info("User {} subscribed to real-time updates", principal.getName());
        return Map.of(
            "type", "SUBSCRIPTION_CONFIRMED",
            "message", "Successfully subscribed to real-time updates",
            "timestamp", System.currentTimeMillis()
        );
    }
    
    @MessageMapping("/ping")
    @SendTo("/topic/pong")
    public Map<String, Object> ping() {
        return Map.of(
            "type", "PONG",
            "timestamp", System.currentTimeMillis()
        );
    }
}