package com.tgbot.Bot;

import com.tgbot.message.MessageService;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.side.service.RegistrationWrapperService;
import com.tgbot.user.UserService;
import com.tgbot.user.UserStateService;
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
    private final RegistrationWrapperService registrationWrapperService;
    private final UserStateService userStateService;


    public void handleUserMessage(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Long userId = update.getMessage().getFrom().getId();
        UserUsabilityState state = userStateService.handleState(userId);
        if (state == null) {
            return; // Блокировка сработала, сообщение уже отправлено внутри handleState
        }

        switch (state) {
            case NEWBIE -> registrationWrapperService.firstMessageHandler(update);
            case SIGN_UP_STAGE -> registrationWrapperService.getSignUpHandler(update);
            case WAITING_EMAIL, WAITING_NAME, WAITING_CITY -> registrationWrapperService.getRegisterHandler(update);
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
