package com.tgbot.Bot;

import com.tgbot.Bot.config.BotConfig;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
@Component
public class BotInitializer {

    private final BotConfig botConfig;
    private final TelegramBotsLongPollingApplication telegramBotsLongPollingApplication;
    private final UpdateDispatcher updateDispatcher;

    public BotInitializer(BotConfig botConfig, TelegramBotsLongPollingApplication tgBots, UpdateDispatcher updateDispatcher) {
        this.botConfig = botConfig;
        this.telegramBotsLongPollingApplication = tgBots;
        this.updateDispatcher = updateDispatcher;
        // конструктор только присваивает, ничего больше
    }

    @PostConstruct
    public void init() {
        try {
            telegramBotsLongPollingApplication.registerBot(botConfig.getBotToken(), updateDispatcher);
            log.info("Подключение установлено!");
        } catch (TelegramApiException e) {
            log.error("registerBot сломался: {}", e.getMessage());
        }
    }
}
