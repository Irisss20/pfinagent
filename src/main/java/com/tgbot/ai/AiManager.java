package com.tgbot.ai;

import com.tgbot.Bot.service.BotService;
import com.tgbot.message.MessageService;
import com.tgbot.side.enums.UserSubscriptionState;
import com.tgbot.side.enums.UserUsabilityState;
import com.tgbot.user.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiManager implements Askable {
    private final AiService aiService;
    private final MessageService messageService;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final UserService userService;
    private final BotService botService;

    public void registerUserCity(Long id, String text, UserUsabilityState state){

            try {
                String city = aiService.extrudeTimezone(text);
                log.info("Город {}", city);
                if (city != null && !city.equalsIgnoreCase("denied")) {
                    userService.saveUserCity(id, city, state);
                    messageService.sendCustomMessage(id, "Город успешно сохранен!");
                    greetingAfterRegistration(id);
                } else if (city != null && city.equalsIgnoreCase("denied")) {
                    log.error("Не получилось вписать город");
                    messageService.sendCustomMessage(id, "Города не существует)");
                }
            } catch (Exception e) {
                log.error("Не удалось обработать... id {}", id, e);
                messageService.sendCustomMessage(id, "Произошла ошибка на сервере. Попробуйте позже.");
            } finally {
                botService.toReceive(id);
                }
    }

    public void greetingAfterRegistration(Long id){
        UserEntity user = userRepository.findByUserId(id).orElseThrow();
        UserProfileEntity userProfile = userProfileRepository.findByUser_UserId(id).orElseThrow();
        String name = userProfile.getFirstName();
        OffsetDateTime joinedAt = user.getJoinedAt();
        String gmt = user.getTimezoneId();
        ChatResponse response = aiService.greetingAi(name, joinedAt, gmt);
        String textResponse = response.getResult().getOutput().getText();
        messageService.sendCustomMessage(id, textResponse);
    }

    public void advancedResponse(Long id, String userMsg, String model) {
        ChatResponse resp = null;
        switch (model){
            case "claude" -> resp = aiService.claudeRequest(userMsg);
            case "gemini" -> resp = aiService.askGemini(userMsg);
            case "gemini-search" -> resp = aiService.askGeminiSearch(userMsg);
        }
        if (resp == null) {
            messageService.sendCustomMessage(id, "Не удалось получить ответ от ИИ.");
            return;
        } else {
            resp.getResult();
        }
        Usage usage = resp.getMetadata().getUsage();
        Integer tokenIn = usage.getPromptTokens();
        Integer tokenOut = usage.getCompletionTokens();
        Integer total = usage.getTotalTokens();
        messageService.sendCustomMessage(id, resp.getResult().getOutput().getText());
        messageService.sendCustomMessage(id, String.format("На запрос %d токенов\nВывод: %d\nОбщий - %d", tokenIn, tokenOut, total));
        messageService.saveMessage(id, userMsg, "user");
        messageService.saveMessage(id, resp.getResult().getOutput().getText(), "model");
    }

    @Override
    public void askAi(Long id, String text, UserSubscriptionState state) {
        if (state == UserSubscriptionState.ALLOWED) {
            advancedResponse(id, text, "claude");
        } else if (state == UserSubscriptionState.TESTER) {
            advancedResponse(id, text, "gemini");
        } else if (state == UserSubscriptionState.DENIED) {
            advancedResponse(id, text, "gemini-search");
        }
    }
}
