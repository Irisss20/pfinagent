package com.tgbot.Bot;

import com.tgbot.enums.UserUsabilityState;
import com.tgbot.services.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.telegram.telegrambots.meta.api.objects.Update;

/**
 * фильтрация потоков, связка всех сервисов для работы с бд
 * все нужные логи и сообщения
 */
@Controller
@RequiredArgsConstructor
public class TelegramBot {
    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);
    private final BotManager bot;
    private final UserService userService;


    public void handleUserMessage(Update update){
        Long userId = update.getMessage().getFrom().getId();
        UserUsabilityState state = userService.ifUserExists(userId)
                ? userService.getUserState(userId)
                : userService.newbieState();
        log.info("Юзер {} в стейте {}", userId, state);
        switch (state){
            case NEWBIE                                      -> bot.firstMessageHandler(update);
            case SIGN_UP_STAGE                               -> bot.getSignUpHandler(update);
            case WAITING_EMAIL, WAITING_NAME -> bot.getRegisterHandler(update);
            case REGISTERED                                  -> bot.simpleHandler(update);
        }
    }
}
