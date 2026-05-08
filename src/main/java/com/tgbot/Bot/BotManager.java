package com.tgbot.Bot;
import com.tgbot.entity.UserEntity;
import com.tgbot.enums.UserUsabilityState;
import com.tgbot.repository.UserRepository;
import com.tgbot.services.RegistrationWrapperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.tgbot.services.MessageService;
import com.tgbot.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Component
@RequiredArgsConstructor
public class BotManager {
    private static final Logger log = LoggerFactory.getLogger(BotManager.class);
    private final MessageService messageService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final RegistrationWrapperService registrationWrapperService;

    public void firstMessageHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();

        userService.userFirstTimeState(userId, msgTime, userName);
        messageService.sendCustomMessage(String.valueOf(userId), "Здравствуй " + update.getMessage().getFrom().getFirstName()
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
                userService.changeUserState(userId, UserUsabilityState.WAITING_NAME);
                messageService.sendCustomMessage(String.valueOf(userId), "Введите ваше имя для регистрации");

            }
            case "не принимаю" -> {
                userService.deleteUserFingerprint(userId);
                messageService.sendCustomMessage(String.valueOf(userId), "Ваш цифровой след удалён из базы данных. Для регистрации, отправьте новое сообщение...");
            }

        }


    }

    public void getRegisterHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();

        UserEntity user = userRepository.findByUserId(userId).orElseThrow();
        UserUsabilityState state = user.getUsabilityState();

        UserUsabilityState newState = registrationWrapperService.waitingResponse(userId, update.getMessage().getText(), state);
        if (newState == UserUsabilityState.REGISTERED) {
            messageService.sendCustomMessage(String.valueOf(userId), "Спасибо за регистрацию!");// ПЛЮС вызов ИИ


        }
    }

    public void simpleHandler (Update update){

    }
}

