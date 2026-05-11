package com.tgbot.Bot;

import com.tgbot.Bot.config.BotConfig;
import com.tgbot.Bot.longpolling.UpdateDispatcher;
import com.tgbot.Bot.webhook.WebhookUpdateDispatcher;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.api.methods.updates.SetWebhook;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.webhook.starter.SpringTelegramWebhookBot;
import org.telegram.telegrambots.webhook.starter.TelegramBotsSpringWebhookApplication;

@Slf4j
@Component
public class BotInitializer {

    private final BotConfig botConfig;
    private final TelegramBotsLongPollingApplication telegramBotsLongPollingApplication;
    private final UpdateDispatcher updateDispatcher;

    private final TelegramBotsSpringWebhookApplication telegramBotsSpringWebhookApplication;
    private final WebhookUpdateDispatcher webhookUpdateDispatcher;
    private SpringTelegramWebhookBot springTelegramWebhookBot;

    public BotInitializer(BotConfig botConfig, TelegramBotsLongPollingApplication telegramBotsLongPollingApplication, UpdateDispatcher updateDispatcher, TelegramBotsSpringWebhookApplication telegramBotsSpringWebhookApplication, WebhookUpdateDispatcher webhookUpdateDispatcher) {
        this.botConfig = botConfig;
        this.telegramBotsLongPollingApplication = telegramBotsLongPollingApplication;
        this.updateDispatcher = updateDispatcher;
        this.telegramBotsSpringWebhookApplication = telegramBotsSpringWebhookApplication;
        this.webhookUpdateDispatcher = webhookUpdateDispatcher;
        this.springTelegramWebhookBot = create();
    }


    public SpringTelegramWebhookBot create() {
        return new SpringTelegramWebhookBot(botConfig.getBotPath(), webhookUpdateDispatcher::handle, null, null);
    }
    @PostConstruct
    public void init() {
        try {
            if (botConfig.getBotMode().equals("webhook")){
            telegramBotsSpringWebhookApplication.registerBot(springTelegramWebhookBot);
            }
            else telegramBotsLongPollingApplication.registerBot(botConfig.getBotToken(), updateDispatcher);
            log.info("Подключение установлено!");
        } catch (TelegramApiException e) {
            log.error("registerBot сломался: {}", e.getMessage());
        }
    }
}
