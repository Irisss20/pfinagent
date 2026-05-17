package com.tgbot.ai;

import com.tgbot.Bot.config.BotConfig;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ai.anthropic.api.AnthropicApi;
@Service
public class AiService {

    private final ChatClient gemini; // Инжектим тот самый клиент из конфига
    private final ChatClient geminiSearch; // Инжектим тот самый клиент из конфига
    private final ChatClient claude; // Инжектим тот самый клиент из конфига
    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    public AiService(@Qualifier("googleChatClient") ChatClient gemini, @Qualifier("googleSearchGeminiClient") ChatClient geminiSearch, @Qualifier("anthropicChatClient") ChatClient claude) {
        this.gemini = gemini;
        this.geminiSearch = geminiSearch;
        this.claude = claude;
    }

    public String askGemini(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return gemini.prompt()
                .user(userMessage)
                .call()
                .content();
    }
    public String askGeminiSearch(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return geminiSearch.prompt()
                .user(userMessage)
                .call()
                .content();
    }

    public String askClaude(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return claude.prompt()
                .user(userMessage)
                .call()
                .content();
    }
    public ChatResponse claudeRequest(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return claude.prompt()
                .user(userMessage)
                .call()
                .chatResponse();
    }

    public ChatClient.CallResponseSpec askGeminiA(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return gemini.prompt()
                .user("Анализируй")
                .options(GoogleGenAiChatOptions.builder()
                        .model("gemini-2.5-pro")
                        .thinkingBudget(8192)
                        .build())
                .call();
    }

    public String templateMsg(){
        return gemini.prompt()
                .user(u -> u
                        .text("Tell me the names of 5 movies whose soundtrack was composed by {composer}")
                        .param("composer", "John Williams"))
                .call()
                .content();

    }


}