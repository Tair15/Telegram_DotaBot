package com.example.dotaskib_bot.config;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TelegramConfig{
    @Bean
    public TelegramClient telegramClient(BotProperties properties){
        return new OkHttpTelegramClient(properties.token());
    }
}
