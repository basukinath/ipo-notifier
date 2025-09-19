package com.ipodigest.notifier.dto;

import com.ipodigest.notifier.notification.ChannelType;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class NotificationResponse {
    
    private boolean success;
    private String message;
    private int totalSent;
    private int totalFailed;
    private List<ChannelResult> results;
    
    @Data
    @Builder
    public static class ChannelResult {
        private ChannelType channelType;
        private boolean success;
        private String messageId;
        private String errorMessage;
        private LocalDateTime timestamp;
    }
}