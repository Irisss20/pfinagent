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
    private static final Logger log = LoggerFactory.getLogger(RegistrationWrapperService.class);

    @Transactional
    public UserUsabilityState waitingResponse(Long id, String text, UserUsabilityState state){
        switch (state){
            case WAITING_NAME -> {
                if(DataInputValidation.isOnlyLetters(text)){
                    userService.registerUserName(id, text);
                    userService.changeUserState(id, UserUsabilityState.WAITING_EMAIL);
                    messageService.sendCustomMessage(String.valueOf(id), "Введите почту");
                    return UserUsabilityState.WAITING_EMAIL;
                } else messageService.sendCustomMessage(String.valueOf(id), "Введите валидное имя");
            }
            case WAITING_EMAIL -> {
                if (DataInputValidation.isEmail(text) && !userService.ifEmailExists(text)){
                    userService.registerUserEmail(id, text);
                    log.info("Пользователь зарегистрирован");
                    userService.changeUserState(id, UserUsabilityState.REGISTERED);
                    return UserUsabilityState.REGISTERED;
                } else messageService.sendCustomMessage(String.valueOf(id), "Введите валидную почту");
            }
        }
        return state;
    }

}
