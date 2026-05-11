package com.tgbot.ai.config;

import com.google.genai.types.GoogleSearch;
import com.google.genai.types.ThinkingConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {
    private static final Logger log = LoggerFactory.getLogger(AiConfig.class);


//    @Bean
//    public ChatClient chatClient(ChatClient.Builder builder) {
//        return builder.build();
//    }
    @Bean
    public ChatClient anthropicChatClient(AnthropicChatModel chatModel) {
        log.info("Клод чат-клиент создан");
        return ChatClient.builder(chatModel).build();
    }

    @Bean("googleChatClient")
    public ChatClient googleChatClient(GoogleGenAiChatModel geminiModel) {
        GoogleGenAiChatOptions options = GoogleGenAiChatOptions.builder()
                .thinkingBudget(0)
                .temperature(0.2)
                .model("gemini-flash-lite-latest")
                .build();

        return ChatClient.builder(geminiModel)
                .defaultOptions(options)
                .build();
    }

    @Bean("googleSearchGeminiClient")
    public ChatClient googleSearchGeminiClient(GoogleGenAiChatModel geminiModel) {
        GoogleGenAiChatOptions options = GoogleGenAiChatOptions.builder()
                .thinkingBudget(0)
                .temperature(0.0)
                .model("gemini-flash-lite-latest")
                .googleSearchRetrieval(true)
                .build();

        return ChatClient.builder(geminiModel)
                .defaultOptions(options)
                .build();
    }
}
