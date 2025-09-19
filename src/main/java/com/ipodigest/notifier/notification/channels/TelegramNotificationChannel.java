package com.ipodigest.notifier.notification.channels;

import com.ipodigest.notifier.notification.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@Slf4j
public class TelegramNotificationChannel extends TelegramLongPollingBot implements NotificationChannel {
    
    @Value("${app.telegram.bot.token:}")
    private String botToken;
    
    @Value("${app.telegram.bot.username:}")
    private String botUsername;
    
    @Override
    public NotificationResult sendNotification(NotificationSubscriber subscriber, NotificationMessage message) {
        try {
            SendMessage sendMessage = SendMessage.builder()
                    .chatId(subscriber.getTelegramChatId())
                    .text(formatMessage(message))
                    .parseMode("HTML")
                    .build();
            
            var sentMessage = execute(sendMessage);
            
            return NotificationResult.success(
                    ChannelType.TELEGRAM,
                    sentMessage.getMessageId().toString(),
                    subscriber.getTelegramChatId()
            );
            
        } catch (TelegramApiException e) {
            log.error("Failed to send Telegram message to {}: {}", subscriber.getTelegramChatId(), e.getMessage());
            return NotificationResult.failure(
                    ChannelType.TELEGRAM,
                    e.getMessage(),
                    subscriber.getTelegramChatId()
            );
        }
    }
    
    @Override
    public ChannelType getChannelType() {
        return ChannelType.TELEGRAM;
    }
    
    @Override
    public boolean isAvailable() {
        return botToken != null && !botToken.isEmpty() && 
               botUsername != null && !botUsername.isEmpty();
    }
    
    @Override
    public boolean validateSubscriber(NotificationSubscriber subscriber) {
        return subscriber.getTelegramChatId() != null && 
               !subscriber.getTelegramChatId().isEmpty();
    }
    
    @Override
    public void onUpdateReceived(Update update) {
        // Handle incoming messages for bot commands
        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            String chatId = update.getMessage().getChatId().toString();
            
            if (messageText.equals("/start")) {
                sendWelcomeMessage(chatId);
            } else if (messageText.equals("/subscribe")) {
                sendSubscriptionInstructions(chatId);
            }
        }
    }
    
    @Override
    public String getBotUsername() {
        return botUsername;
    }
    
    @Override
    public String getBotToken() {
        return botToken;
    }
    
    private String formatMessage(NotificationMessage message) {
        StringBuilder formatted = new StringBuilder();
        
        if (message.getTitle() != null) {
            formatted.append("<b>").append(message.getTitle()).append("</b>\n\n");
        }
        
        formatted.append(message.getContent());
        
        return formatted.toString();
    }
    
    private void sendWelcomeMessage(String chatId) {
        try {
            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text("Welcome to IPO Notifier Bot! 🚀\n\n" +
                          "Get daily IPO updates and alerts.\n" +
                          "Use /subscribe to get started.")
                    .build();
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send welcome message: {}", e.getMessage());
        }
    }
    
    private void sendSubscriptionInstructions(String chatId) {
        try {
            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text("To subscribe to IPO notifications:\n\n" +
                          "1. Visit our website\n" +
                          "2. Add your Telegram Chat ID: " + chatId + "\n" +
                          "3. Enable Telegram notifications\n\n" +
                          "You'll receive daily IPO updates!")
                    .build();
            execute(message);
        } catch (TelegramApiException e) {
            log.error("Failed to send subscription instructions: {}", e.getMessage());
        }
    }
}