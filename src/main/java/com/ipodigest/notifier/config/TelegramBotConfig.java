package com.ipodigest.notifier.config;

import com.ipodigest.notifier.notification.channels.TelegramNotificationChannel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@Slf4j
@RequiredArgsConstructor
public class TelegramBotConfig implements CommandLineRunner {
    
    private final TelegramBotsApi telegramBotsApi;
    private final TelegramNotificationChannel telegramBot;
    
    @Override
    public void run(String... args) {
        try {
            if (telegramBot.isAvailable()) {
                telegramBotsApi.registerBot(telegramBot);
                log.info("Telegram bot registered successfully");
            } else {
                log.warn("Telegram bot not configured - skipping registration");
            }
        } catch (TelegramApiException e) {
            log.error("Failed to register Telegram bot: {}", e.getMessage());
        }
    }
}