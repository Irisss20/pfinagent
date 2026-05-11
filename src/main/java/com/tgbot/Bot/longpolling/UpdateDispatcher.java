package com.tgbot.Bot.longpolling;

import com.tgbot.Bot.TelegramBot;
import com.tgbot.user.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.Executor;

/*
* только настройка многопоточности и метод для перенаправления потоков(точка входа)
*/
@Component
public class UpdateDispatcher implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(UpdateDispatcher.class);
    @Qualifier("executorTask")
    private final Executor executor;
    private final TelegramBot telegramBot;
    public UpdateDispatcher(@Qualifier("executorTask") Executor executor, UserService userService, TelegramBot telegramBot) {
        this.executor = executor;
        this.telegramBot = telegramBot;
    }

    @Override
    public void consume(Update update) {
        executor.execute(() -> {
            log.info("Получил сообщение");
            log.info(update.getMessage().getText());
            telegramBot.handleUserMessage(update);

        });

    }
}

