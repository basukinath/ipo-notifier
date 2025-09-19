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
public class SmsNotificationChannel implements NotificationChannel {
    
    @Value("${app.twilio.account.sid:}")
    private String accountSid;
    
    @Value("${app.twilio.auth.token:}")
    private String authToken;
    
    @Value("${app.twilio.phone.number:}")
    private String fromPhoneNumber;
    
    @PostConstruct
    public void init() {
        if (isAvailable()) {
            Twilio.init(accountSid, authToken);
            log.info("Twilio SMS service initialized");
        }
    }
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            String smsContent = formatSmsMessage(message);
            
            Message twilioMessage = Message.creator(
                    new PhoneNumber(subscriber.getPhoneNumber()),
                    new PhoneNumber(fromPhoneNumber),
                    smsContent
            ).create();
            
            return NotificationResult.success(
                    ChannelType.SMS,
                    twilioMessage.getSid(),
                    subscriber.getPhoneNumber()
            );
            
        } catch (Exception e) {
            log.error("Failed to send SMS to {}: {}", subscriber.getPhoneNumber(), e.getMessage());
            return NotificationResult.failure(
                    ChannelType.SMS,
                    e.getMessage(),
                    subscriber.getPhoneNumber()
            );
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.SMS;
    }
    
    @Override
    public boolean isAvailable() {
        return accountSid != null && !accountSid.isEmpty() &&
               authToken != null && !authToken.isEmpty() &&
               fromPhoneNumber != null && !fromPhoneNumber.isEmpty();
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        String phoneNumber = subscriber.getPhoneNumber();
        return phoneNumber != null && 
               phoneNumber.matches("^\\+[1-9]\\d{1,14}$"); // E.164 format
    }
    
    private String formatSmsMessage(NotificationMessage message) {
        StringBuilder sms = new StringBuilder();
        
        if (message.getTitle() != null) {
            sms.append(message.getTitle()).append("\n\n");
        }
        
        // Truncate content for SMS (160 character limit consideration)
        String content = message.getContent();
        if (content.length() > 140) {
            content = content.substring(0, 137) + "...";
        }
        
        sms.append(content);
        
        return sms.toString();
    }
}