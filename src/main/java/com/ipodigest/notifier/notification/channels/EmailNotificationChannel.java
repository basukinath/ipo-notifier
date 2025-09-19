package com.ipodigest.notifier.notification.channels;

import com.ipodigest.notifier.notification.*;
import com.ipodigest.notifier.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class EmailNotificationChannel implements NotificationChannel {
    
    private final EmailService emailService;
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            // Convert to legacy format for existing email service
            boolean sent = emailService.sendTestDigestEmail(subscriber.getEmail(), List.of());
            
            if (sent) {
                return NotificationResult.success(ChannelType.EMAIL, "email_msg", subscriber.getEmail());
            } else {
                return NotificationResult.failure(ChannelType.EMAIL, "Email send failed", subscriber.getEmail());
            }
            
        } catch (Exception e) {
            log.error("Failed to send email notification to {}: {}", subscriber.getEmail(), e.getMessage());
            return NotificationResult.failure(ChannelType.EMAIL, e.getMessage(), subscriber.getEmail());
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.EMAIL;
    }
    
    @Override
    public boolean isAvailable() {
        return true; // Email service is always available
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        String email = subscriber.getEmail();
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
}