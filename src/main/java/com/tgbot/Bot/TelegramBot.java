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
        executor.execute(() -> {log.info("Получил сообщение");
        try {
            log.info(returnMethod(update));
            log.info(returnMethod2(update));
            log.info(returnMethod3(update));
            log.info(returnMethod4(update));
        } catch (InterruptedException e) {
            log.error("Ошибка потоков");
        }
    });
    }

    String returnMethod(Update update) throws InterruptedException {
        log.info("Метод один");
//        Thread.sleep(2000);

        return update.getMessage().getFrom().getId() + "- Пользователь";
    }
    String returnMethod2(Update update) throws InterruptedException {
        log.info("Метод два");
        Thread.sleep(4000);

        return update.getMessage().getFrom().getId() + "- Пользователь";
    }
    String returnMethod3(Update update) throws InterruptedException {
        log.info("Метод три");
        Thread.sleep(6000);

        return update.getMessage().getFrom().getId() + "- Пользователь";
    }
    String returnMethod4(Update update) throws InterruptedException {
        log.info("Метод четыре");
        Thread.sleep(8000);

        return update.getMessage().getFrom().getId() + "- Пользователь";
    }
}
