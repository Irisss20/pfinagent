package com.tgbot.Bot;

import com.tgbot.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Component
@RequiredArgsConstructor
public class TelegramBot {
    private final UserService userService;

    public void handleUserMessage(Update update){
        try {
        userService.sendMessage(update);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}
