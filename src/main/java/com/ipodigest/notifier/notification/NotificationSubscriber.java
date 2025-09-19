package com.ipodigest.notifier.notification;

import lombok.Builder;
import lombok.Data;

import java.util.Map;
import java.util.Set;


@Data
@Builder
public class NotificationSubscriber {
    
    private final Long id;
    private final String email;
    private final String telegramChatId;
    private final String whatsappNumber;
    private final String slackUserId;
    private final String discordUserId;
    private final String phoneNumber;
    private final String webhookUrl;
    private final Set<ChannelType> enabledChannels;
    private final Map<String, Object> preferences;
    
    public String getContactInfo(ChannelType channelType) {
        return switch (channelType) {
            case EMAIL -> email;
            case TELEGRAM -> telegramChatId;
            case WHATSAPP -> whatsappNumber;
            case SLACK -> slackUserId;
            case DISCORD -> discordUserId;
            case SMS -> phoneNumber;
            case WEBHOOK -> webhookUrl;
        };
    }
    
    public boolean isChannelEnabled(ChannelType channelType) {
        return enabledChannels != null && enabledChannels.contains(channelType);
    }
}