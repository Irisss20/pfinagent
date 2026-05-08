package com.tgbot.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final TelegramClient telegramClient;

    public void sendCustomMessage(String chatId, String message) {
        try {
            SendMessage sendMessage = new SendMessage(chatId, message);
            telegramClient.execute(sendMessage);

        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendMessageSuccess(String chatId){
        try {
            SendMessage sendMessage = new SendMessage(chatId, "я получил сообщение)");
            telegramClient.execute(sendMessage);

        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }

    }
}
