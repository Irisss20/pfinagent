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

    @Bean
    public ChatClient anthropicChatClient(AnthropicChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

    @Bean("googleChatClient")
    public ChatClient googleChatClient(GoogleGenAiChatModel geminiModel) {
        return ChatClient.builder(geminiModel).build();
    }

    @Bean("greetingAi")
    public ChatClient greetingAi(GoogleGenAiChatModel geminiModel) {
        GoogleGenAiChatOptions options = GoogleGenAiChatOptions.builder()
                .thinkingBudget(512)
                .temperature(1.0)
                .model("gemini-2.5-flash-lite")
                .build();

        return ChatClient.builder(geminiModel)
                .defaultOptions(options)
                .build();
    }


}
