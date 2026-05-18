package com.tgbot.side.service;

import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.message.MessageService;
import com.tgbot.user.UserService;
import com.tgbot.side.util.DataInputValidation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RegistrationWrapperService {
    private final MessageService messageService;
    private final UserService userService;

    public UserUsabilityState waitingResponse(Long id, String text, UserUsabilityState state){
        switch (state) {
            case WAITING_NAME -> {
                if (DataInputValidation.isOnlyLetters(text)) {
                    userService.registerUserName(id, text, UserUsabilityState.WAITING_EMAIL);
                    messageService.sendCustomMessage(id, "Введите почту");
                    return UserUsabilityState.WAITING_EMAIL;
                } else messageService.sendCustomMessage(id, "Введите валидное имя");
            }
            case WAITING_EMAIL -> {
                if (DataInputValidation.isEmail(text) && !userService.ifEmailExists(text)) {
                    userService.registerUserEmail(id, text, UserUsabilityState.WAITING_CITY);
                    messageService.sendCustomMessage(id, "Введите ваш город");
                    return UserUsabilityState.WAITING_CITY;
                } else messageService.sendCustomMessage(id, "Введите валидную почту");
            }
            case WAITING_CITY -> {
                if (DataInputValidation.isOnlyLetters(text)) {
                    userService.registerUserCity(id, text, UserUsabilityState.REGISTERED);
                    return UserUsabilityState.REGISTERED;
                } else messageService.sendCustomMessage(id, "Введите валидный город");
            }
        }
        return state;
    }

}
