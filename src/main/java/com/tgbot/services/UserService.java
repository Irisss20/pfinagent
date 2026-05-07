package com.tgbot.services;

import com.tgbot.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final TelegramClient telegramClient;

    private  boolean checkUserExists(Long userId){
        if(userRepository.existsById(userId)){
            System.out.println("User is in the DB");
            return true;
        }
            System.out.println("User is NOT in the DB");
            return false;
    }

    public void sendMessage(Update update) throws TelegramApiException {

        SendMessage sendMessage = new SendMessage(String.valueOf(update.getMessage().getChatId()),
                "я получил сообщение...");
            telegramClient.execute(sendMessage);

    }
}
