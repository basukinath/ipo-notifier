package com.ipodigest.notifier.dto;

import com.ipodigest.notifier.model.IpoSubscription;
import com.ipodigest.notifier.notification.ChannelType;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

@Data
public class NotificationSubscriptionRequest {
    
    @NotNull
    private Long subscriberId;
    
    @NotNull
    private Long ipoEventId;
    
    private IpoSubscription.NotificationFrequency frequency = IpoSubscription.NotificationFrequency.DAILY;
    
    private Set<ChannelType> enabledChannels;
    
    private String telegramChatId;
    private String whatsappNumber;
    private String phoneNumber;
    private String slackUserId;
    private String discordUserId;
    private String webhookUrl;
}