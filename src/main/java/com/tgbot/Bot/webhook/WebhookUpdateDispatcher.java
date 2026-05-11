package com.tgbot.Bot.webhook;

import com.tgbot.Bot.TelegramBot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.botapimethods.BotApiMethod;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
public class WebhookUpdateDispatcher {
    private final TelegramBot telegramBot;

    public BotApiMethod<?> handle(Update update) {
        telegramBot.handleUserMessage(update);
        return null;
    }
}