package com.ipodigest.notifier.notification;

import lombok.Builder;
import lombok.Data;

import java.util.Map;


@Data
@Builder
public class NotificationMessage {
    
    private final String title;
    private final String content;
    private final String htmlContent;
    private final MessageType type;
    private final Map<String, Object> metadata;
    
    public enum MessageType {
        DIGEST,
        VERIFICATION,
        ALERT,
        REMINDER,
        WELCOME
    }
}