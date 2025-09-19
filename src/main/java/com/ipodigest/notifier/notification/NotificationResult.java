package com.ipodigest.notifier.notification;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@Builder
public class NotificationResult {
    
    private final boolean success;
    private final String messageId;
    private final String errorMessage;
    private final ChannelType channelType;
    private final LocalDateTime timestamp;
    private final String recipientId;
    
    public static NotificationResult success(ChannelType channelType, String messageId, String recipientId) {
        return NotificationResult.builder()
                .success(true)
                .channelType(channelType)
                .messageId(messageId)
                .recipientId(recipientId)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static NotificationResult failure(ChannelType channelType, String errorMessage, String recipientId) {
        return NotificationResult.builder()
                .success(false)
                .channelType(channelType)
                .errorMessage(errorMessage)
                .recipientId(recipientId)
                .timestamp(LocalDateTime.now())
                .build();
    }
}