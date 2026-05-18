package com.tgbot.Bot;

import com.tgbot.ai.AiManager;
import com.tgbot.message.MessageService;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.side.service.RegistrationWrapperService;
import com.tgbot.subsciption.SubscriptionService;
import com.tgbot.user.UserEntity;
import com.tgbot.user.UserRepository;
import com.tgbot.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

@Slf4j
@Component
@RequiredArgsConstructor
public class BotManager {
    private final MessageService messageService;
    private final UserRepository userRepository;
    private final AiManager aiManager;
    private final SubscriptionService subscriptionService;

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

