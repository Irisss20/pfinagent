package com.tgbot.Bot;

import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.user.UserEntity;
import com.tgbot.user.UserRepository;
import com.tgbot.user.UserService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final UserRepository userRepository;


    public void handleUserMessage(Update update){
        Long userId = update.getMessage().getFrom().getId();
        UserEntity user = userRepository.findByUserId(userId).orElseThrow();
        UserSubscriptionState subState = user.getSubscriptionState();
        UserUsabilityState state = userService.ifUserExists(userId)
                ? userService.getUserState(userId)
                : userService.newbieState();
        log.info("Юзер {} в стейте {}", userId, state);
        switch (state){
            case NEWBIE                                      -> bot.firstMessageHandler(update);
            case SIGN_UP_STAGE                               -> bot.getSignUpHandler(update);
            case WAITING_EMAIL, WAITING_NAME -> bot.getRegisterHandler(update);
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
