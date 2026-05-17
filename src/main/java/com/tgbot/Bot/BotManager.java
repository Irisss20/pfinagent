package com.tgbot.Bot;

import com.tgbot.ai.AiManager;
import com.tgbot.ai.AiService;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.subsciption.SubscriptionService;
import com.tgbot.user.UserEntity;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.user.UserRepository;
import com.tgbot.side.service.RegistrationWrapperService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.tgbot.message.MessageService;
import com.tgbot.user.UserService;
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
    private final AiService aiService;
    private final AiManager aiManager;
    private final SubscriptionService subscriptionService;

    public void firstMessageHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        Integer msgTime = update.getMessage().getDate();
        String userName = update.getMessage().getFrom().getFirstName();

        userService.userFirstTimeState(userId, msgTime, userName);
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
                    userService.changeUserState(userId, UserUsabilityState.WAITING_NAME);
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

        UserEntity user = userRepository.findByUserId(userId).orElseThrow();
        UserUsabilityState state = user.getUsabilityState();

        UserUsabilityState newState = registrationWrapperService.waitingResponse(userId, update.getMessage().getText(), state);
        if (newState == UserUsabilityState.REGISTERED) {
            messageService.sendCustomMessage(userId, "Спасибо за регистрацию!");// ПЛЮС вызов ИИ


        }
    }

    // Доступ к ИИ после регистрации
    public void stateHandler(Update update) {
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        String userText = update.getMessage().getText();

        if(userText.equalsIgnoreCase("1.клод")){
            subscriptionService.changeUserState(userId, UserSubscriptionState.ALLOWED);
            messageService.sendCustomMessage(userId, "ВЫБРАН КЛОД");
        } else if (userText.equalsIgnoreCase("2.гемини")) {
            subscriptionService.changeUserState(userId, UserSubscriptionState.DENIED);
            messageService.sendCustomMessage(userId, "ВЫБРАН ГЕМИНИ");

        } else if (userText.equalsIgnoreCase("3.гемини поиск")) {
            subscriptionService.changeUserState(userId, UserSubscriptionState.TESTER);
            messageService.sendCustomMessage(userId, "ВЫБРАН ГЕМИНИ С ГУГЛОМ");

        }
    }

    public void aiHandler(Update update){
        Long userId = update.getMessage().getFrom().getId(); // айди пользователя и айди чата воедино
        String userText = update.getMessage().getText();
        UserEntity user = userRepository.findByUserId(userId).orElseThrow();
        UserSubscriptionState state = user.getSubscriptionState();

        aiManager.askAi(userId, userText, state);
    }
}

