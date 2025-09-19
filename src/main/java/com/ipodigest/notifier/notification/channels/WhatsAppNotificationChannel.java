package com.ipodigest.notifier.notification.channels;

import com.ipodigest.notifier.notification.*;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
@Slf4j
public class WhatsAppNotificationChannel implements NotificationChannel {
    
    @Value("${app.twilio.account.sid:}")
    private String accountSid;
    
    @Value("${app.twilio.auth.token:}")
    private String authToken;
    
    @Value("${app.twilio.whatsapp.number:}")
    private String fromWhatsAppNumber;
    
    @PostConstruct
    public void init() {
        if (isAvailable()) {
            Twilio.init(accountSid, authToken);
            log.info("Twilio WhatsApp service initialized");
        }
    }
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            String whatsappContent = formatWhatsAppMessage(message);
            
            Message twilioMessage = Message.creator(
                    new PhoneNumber("whatsapp:" + subscriber.getWhatsappNumber()),
                    new PhoneNumber("whatsapp:" + fromWhatsAppNumber),
                    whatsappContent
            ).create();
            
            return NotificationResult.success(
                    ChannelType.WHATSAPP,
                    twilioMessage.getSid(),
                    subscriber.getWhatsappNumber()
            );
            
        } catch (Exception e) {
            log.error("Failed to send WhatsApp message to {}: {}", subscriber.getWhatsappNumber(), e.getMessage());
            return NotificationResult.failure(
                    ChannelType.WHATSAPP,
                    e.getMessage(),
                    subscriber.getWhatsappNumber()
            );
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.WHATSAPP;
    }
    
    @Override
    public boolean isAvailable() {
        return accountSid != null && !accountSid.isEmpty() &&
               authToken != null && !authToken.isEmpty() &&
               fromWhatsAppNumber != null && !fromWhatsAppNumber.isEmpty();
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        String whatsappNumber = subscriber.getWhatsappNumber();
        return whatsappNumber != null && 
               whatsappNumber.matches("^\\+[1-9]\\d{1,14}$"); // E.164 format
    }
    
    private String formatWhatsAppMessage(NotificationMessage message) {
        StringBuilder whatsapp = new StringBuilder();
        
        if (message.getTitle() != null) {
            whatsapp.append("*").append(message.getTitle()).append("*\n\n");
        }
        
        whatsapp.append(message.getContent());
        
        // Add emojis for better engagement
        if (message.getType() == NotificationMessage.MessageType.DIGEST) {
            whatsapp.append("\n\n📈 IPO Notifier");
        } else if (message.getType() == NotificationMessage.MessageType.ALERT) {
            whatsapp.append("\n\n🚨 Alert");
        }
        
        return whatsapp.toString();
    }
}