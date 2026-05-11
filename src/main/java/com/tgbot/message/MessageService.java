package com.tgbot.message;

import com.tgbot.side.enums.MessageRoleState;
import com.tgbot.user.UserEntity;
import com.tgbot.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final TelegramClient telegramClient;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public void sendCustomMessage(Long chatId, String message) {
        try {
            SendMessage sendMessage = new SendMessage(String.valueOf(chatId), message);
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

    public void saveMessage(Long userId, String text, String role){
        MessageRoleState state = MessageRoleState.valueOf(role.toUpperCase());
        UserEntity user = userRepository.findByUserId(userId)
                .orElseThrow(()->new RuntimeException("Пользователь не обнаружен"));
        MessageEntity message = new MessageEntity();
        message.setText(text);
        message.setUser(user); //инициализация к сообщению узер айди для поиска исключительно его сообщений с чатом
        message.setMessageRole(state);
        messageRepository.save(message);
    }
}
