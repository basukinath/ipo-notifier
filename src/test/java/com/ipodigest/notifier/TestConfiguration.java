package com.ipodigest.notifier;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import static org.mockito.Mockito.mock;

@TestConfiguration
public class TestConfiguration {
    
    @Bean
    @Primary
    public TelegramBotsApi mockTelegramBotsApi() throws TelegramApiException {
        return mock(TelegramBotsApi.class);
    }
}