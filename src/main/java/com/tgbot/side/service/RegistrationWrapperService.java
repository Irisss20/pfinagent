package com.tgbot.side.service;

import com.tgbot.Bot.service.BotService;
import com.tgbot.ai.AiManager;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.message.MessageService;
import com.tgbot.user.UserEntity;
import com.tgbot.user.UserRepository;
import com.tgbot.user.UserService;
import com.tgbot.side.util.DataInputValidation;
import com.tgbot.user.UserStateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.util.concurrent.CompletableFuture;
@Slf4j
@Component
@RequiredArgsConstructor
public class RegistrationWrapperService {
    private final MessageService messageService;
    private final UserService userService;
    private final AiManager aiManager;
    private final UserStateService userStateService;
    private final BotService botService;

    public void firstMessageHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();
        userService.userFirstTimeState(userId, msgTime);
        messageService.sendCustomMessage(userId, "Здравствуйте, " + update.getMessage().getFrom().getFirstName()
                + "\nДля работы с ботом надо принять условия для работы"
                + "\nНапишите \"принимаю\"");
    }

    public void getSignUpHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();
        String switchIn = "";
        if (update.getMessage().getText().trim().equalsIgnoreCase("принимаю")
                || update.getMessage().getText().trim().equalsIgnoreCase("не принимаю")) {
            switchIn = update.getMessage().getText().toLowerCase();
        }
        switch (switchIn) {
            case "принимаю" -> {
                boolean stateChanged = false;
                try {
                    userStateService.changeUserState(userId, UserUsabilityState.WAITING_NAME);
                    stateChanged = true;
                } catch (Exception e) {
                    messageService.sendCustomMessage(userId, "Ошибка сервера, повторите позже...");
                    log.error("Проблемы на сервере...");
                }

                if(stateChanged){
                    messageService.sendCustomMessage(userId, "Введите ваше имя для регистрации");
                }

            }
            case "не принимаю" -> {
                boolean userDeleted = false;
                try {
                    userService.deleteUserFingerprint(userId);
                    userDeleted = true;
                } catch (Exception e) {
                    messageService.sendCustomMessage(userId, "Ошибка сервера, повторите позже...");
                    log.error("Проблемы на сервере...");
                }
                if (userDeleted) {
                    messageService.sendCustomMessage(userId, "Ваш цифровой след удалён из базы данных. Для регистрации, отправьте новое сообщение...");
                }
            }
            default ->
                    messageService.sendCustomMessage(userId, "Пожалуйста, напишите четко: 'Принимаю' или 'Пе принимаю'");

        }
    }

    public void getRegisterHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();

        UserEntity user = userService.getUserById(userId);
        UserUsabilityState state = user.getUsabilityState();
        waitingResponse(userId, update.getMessage().getText(), state);
    }

    public void waitingResponse(Long id, String text, UserUsabilityState state){
        switch (state) {
            case WAITING_NAME -> {
                if (DataInputValidation.isOnlyLetters(text)) {
                    userService.registerUserName(id, text, UserUsabilityState.WAITING_EMAIL);
                    messageService.sendCustomMessage(id, "Введите почту");
                } else messageService.sendCustomMessage(id, "Введите валидное имя");
            }
            case WAITING_EMAIL -> {
                if (DataInputValidation.isEmail(text) && !userService.ifEmailExists(text)) {
                    userService.registerUserEmail(id, text, UserUsabilityState.WAITING_CITY);
                    messageService.sendCustomMessage(id, "Введите ваш город");
                } else messageService.sendCustomMessage(id, "Введите валидную почту");
            }
            case WAITING_CITY -> {

                if (DataInputValidation.isOnlyLetters(text)) {
                    botService.toPrevent(id);
                    CompletableFuture.runAsync(
                            ()-> aiManager.registerUserCity(id, text, UserUsabilityState.REGISTERED)
                    );
                } else messageService.sendCustomMessage(id, "Введите валидный город");
            }
        }
    }

}
