package com.tgbot.Bot.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Configuration
public class BotConfig {
    private static final Logger log = LoggerFactory.getLogger(BotConfig.class);
    @Value("${botToken}")
    private String botToken;

    @Bean
    public TelegramBotsLongPollingApplication createConnection(){ //без ошибок
        log.info("Объект для создания подключения создан");
        return new TelegramBotsLongPollingApplication();
    }

    @Bean
    public String getBotToken(){
        log.info("Бот токен получен");
        return botToken;
    }

    @Bean
    public TelegramClient createSender(){ //без ошибок
        log.info("Объект для отправки сообщений создан");
        return new OkHttpTelegramClient(this.botToken);
    }


}


