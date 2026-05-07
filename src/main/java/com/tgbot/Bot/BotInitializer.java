package com.tgbot.Bot;

import com.tgbot.config.BotConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
public class BotInitializer {

    private static final Logger log = LoggerFactory.getLogger(BotInitializer.class);
    private final BotConfig botConfig;
    private final TelegramBotsLongPollingApplication telegramBotsLongPollingApplication;
    private final UpdateDispatcher updateDispatcher;



    public BotInitializer(BotConfig botConfig, TelegramBotsLongPollingApplication tgBots, UpdateDispatcher updateDispatcher) {
        this.botConfig = botConfig;
        this.telegramBotsLongPollingApplication = tgBots;
        this.updateDispatcher = updateDispatcher;
        try {
        tgBots.registerBot(botConfig.getBotToken(), updateDispatcher);
        log.info("Подключение установлено!");

        } catch (TelegramApiException e) {
            log.error("registerBot сломался, возможно из за токена{}", String.valueOf(e));
        }

    }


}
