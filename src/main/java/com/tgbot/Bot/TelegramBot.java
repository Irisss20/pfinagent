package com.tgbot.Bot;

import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.telegram.telegrambots.meta.api.objects.Update;

/**
 * фильтрация потоков, связка всех сервисов для работы с бд
 * все нужные логи и сообщения
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class TelegramBot {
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
            case WAITING_EMAIL, WAITING_NAME, WAITING_CITY -> bot.getRegisterHandler(update);
            case REGISTERED -> {
                String text = update.getMessage().getText();

                // сначала проверяем команды переключения
                if (text.equalsIgnoreCase("1.клод") || text.equalsIgnoreCase("2.гемини") || text.equalsIgnoreCase("3.гемини поиск")) {
                    bot.stateHandler(update);
                } else bot.aiHandler(update);
            }
        }
    }
}
