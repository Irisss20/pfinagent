package com.tgbot.ai;

import com.tgbot.message.MessageService;
import com.tgbot.side.enums.UserSubscriptionState;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiManager implements Askable {
    private final AiService aiService;
    private final MessageService messageService;


    public void advancedResponseClaude(Long id, String userMsg) {
        ChatResponse resp = aiService.claudeRequest(userMsg);
        Usage usage = resp.getMetadata().getUsage();
        Integer tokenIn = usage.getPromptTokens();
        Integer tokenOut = usage.getCompletionTokens();
        Integer total = usage.getTotalTokens();
        messageService.sendCustomMessage(id, resp.getResult().getOutput().getText());
        messageService.sendCustomMessage(id, String.format("На запрос %d токенов\nВывод: %d\nОбщий - %d", tokenIn, tokenOut, total));
    }

    public void responseGemini(Long id, String userMsg) {
        String resp = aiService.askGemini(userMsg);
        messageService.sendCustomMessage(id, resp);
    }


    public void templateTrigger(Long id, String userMsg) {
        String answer = aiService.templateMsg();
        messageService.sendCustomMessage(id, answer);
    }

    @Override
    public void askAi(Long id, String text, UserSubscriptionState state) {
        String response = "";
        if (state == UserSubscriptionState.ALLOWED) {
            response = aiService.askClaude(text);
        } else if (state == UserSubscriptionState.TESTER) {
            response = aiService.askGeminiSearch(text);
        } else if (state == UserSubscriptionState.DENIED) {
            response = aiService.askGemini(text);
        }

        messageService.sendCustomMessage(id, response);
    }
}
