package com.tgbot.config;

import com.tgbot.Bot.TelegramBot;
import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Configuration
public class BotConfig {
    private static final Logger log = LoggerFactory.getLogger(BotConfig.class);
    TelegramBotsLongPollingApplication tgBots;
    TelegramBot telegramBot;
    String botToken;
    BotConfig(TelegramBot telegramBot, @Value("${botToken}") String botToken) throws TelegramApiException {
        this.telegramBot = telegramBot;
        this.botToken = botToken;
        this.tgBots = new TelegramBotsLongPollingApplication();
        tgBots.registerBot(botToken, telegramBot);
        log.info("Конструктор бот конфига");
    }
    @Bean
    public TelegramClient createSender(){
        log.info("Объект отправки сообщений");
        return new OkHttpTelegramClient(this.botToken);
    }


}


