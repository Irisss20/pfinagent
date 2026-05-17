package com.tgbot.Bot.webhook;

import com.tgbot.Bot.TelegramBot;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.Executor;

@Slf4j
@Component
public class WebhookUpdateDispatcher {
    private final TelegramBot telegramBot;
    private final Executor executor;

    public WebhookUpdateDispatcher(TelegramBot telegramBot, @Qualifier("executorTask") Executor executor) {
        this.telegramBot = telegramBot;
        this.executor = executor;
    }

    public BotApiMethod<?> handle(Update update) {
        executor.execute(() -> {
            log.info("Получил сообщение");
            log.info(update.getMessage().getText());
            telegramBot.handleUserMessage(update);

        });

        return null;
    }
}