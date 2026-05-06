package com.tgbot.Bot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.Executor;

@Component
public class TelegramBot implements LongPollingSingleThreadUpdateConsumer {
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    @Qualifier("executorTask")
    private final Executor executor;
    public TelegramBot(@Qualifier("executorTask") Executor executor) {
        this.executor = executor;
    }

    @Override
    public void consume(Update update) {
        executor.execute(() -> {
            log.info("Получил сообщение");
            });
    }
}

