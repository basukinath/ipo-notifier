package com.ipodigest.notifier.notification;


public enum ChannelType {
    EMAIL("email"),
    TELEGRAM("telegram"),
    WHATSAPP("whatsapp"),
    SLACK("slack"),
    DISCORD("discord"),
    SMS("sms"),
    WEBHOOK("webhook");
    
    private final String value;
    
    ChannelType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static ChannelType fromValue(String value) {
        for (ChannelType type : values()) {
            if (type.value.equalsIgnoreCase(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown channel type: " + value);
    }
}