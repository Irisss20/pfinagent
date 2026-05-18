package com.tgbot.ai;

import com.tgbot.side.util.TimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Slf4j
@Service
public class AiService {

    private final ChatClient gemini; // Инжектим тот самый клиент из конфига
    private final ChatClient claude; // Инжектим тот самый клиент из конфига
    private final ChatClient greetingAi;

    public AiService(@Qualifier("googleChatClient") ChatClient gemini,
                     @Qualifier("anthropicChatClient") ChatClient claude,
                     @Qualifier("greetingAi") ChatClient greetingAi)
    {
        this.gemini = gemini;
        this.claude = claude;
        this.greetingAi = greetingAi;
    }
    public String extrudeTimezone = "Ты умный поисковик, задача которого определять часовой пояс. Отдай СТРОГО в формате: \"Europe/Moscow\". Если пришел некорректный ввод или если нет такого города, отправь слово denied";

    public ChatResponse greetingAi(Long id, String name, OffsetDateTime date, String gmt){
        String time = TimeUtil.convertToFormattedTime(date, gmt);
        log.info("Время формат - {}", time);
        log.info("Отправка запроса в ИИ...");
        return greetingAi.prompt()
                .user(String.format("Ты должен поприветствоваться с новым пользователем, его зовут %s, он зарегистрировался %s", name, time ))
                .call()
                .chatResponse();
    }

    public String extrudeTimezone(String message){
        return gemini.prompt()
                .system(extrudeTimezone)
                .options(GoogleGenAiChatOptions.builder()
                        .temperature(0.0)
                        .thinkingBudget(0)
                        .model("gemini-flash-lite-latest")
                        .thinkingBudget(512)
                        .googleSearchRetrieval(true)
                        .build())
                .user(message)
                .call()
                .content();
    }

    public ChatResponse askGemini(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return gemini.prompt()
                .user(userMessage)
                .options(GoogleGenAiChatOptions.builder()
                        .model("gemini-flash-latest")
                        .temperature(0.5)
                        .thinkingBudget(0)
                        .build())
                .call()
                .chatResponse();
    }
    public ChatResponse askGeminiSearch(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return gemini.prompt()
                .user(userMessage)
                .options(GoogleGenAiChatOptions.builder().model("gemini-flash-lite-latest")
                        .temperature(0.0)
                        .thinkingBudget(0)
                        .googleSearchRetrieval(true)
                        .build())
                .call()
                .chatResponse();
    }

    public ChatResponse claudeRequest(String userMessage) {
        log.info("Отправка запроса в ИИ...");

        return claude.prompt()
                .user(userMessage)
                .call()
                .chatResponse();
    }
}