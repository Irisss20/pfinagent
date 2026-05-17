package com.tgbot.Bot.config;

import com.tgbot.Bot.webhook.WebhookUpdateDispatcher;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import org.telegram.telegrambots.webhook.starter.SpringTelegramWebhookBot;

@Configuration
@RequiredArgsConstructor
public class BotConfig {
    private static final Logger log = LoggerFactory.getLogger(BotConfig.class);
    @Value("${bot.token:}")
    private String botToken;
    @Value("${bot.mode:}") // longpolling или webhook
    private String botMode;
    @Value("${bot.webhook.url:}")
    private String webhookUrl;
    @Value("${bot.path}")
    private String botPath;

    @Bean
    public TelegramBotsLongPollingApplication createLongpollingConnection() { //без ошибок
        log.info("Агент Longpolling подключения создан");
        return new TelegramBotsLongPollingApplication();
    }

//    @Bean
//    @ConditionalOnProperty(name = "bot.mode", havingValue = "webhook")
//    public SpringTelegramWebhookBot createWebhookConnection() {
//        return new SpringTelegramWebhookBot(getBotPath(), webhookUpdateDispatcher::handle, null, null);
//    }

    @Bean
    public TelegramClient createSender() { //без ошибок
        log.info("Клиент отправки сообщений создан");
        return new OkHttpTelegramClient(this.botToken);
    }

    @Bean
    public String getBotToken() {
        log.info("Бот токен получен");
        return botToken;
    }

    @Bean
    public String getWebhookUrl() {
        log.info("Webhook url получен");
        return botToken;
    }

    @Bean
    public String getBotMode() {
        log.info("Режим получения настроен");
        return botToken;
    }

    @Bean
    public String getBotPath() {
        return botPath;
    }



}


