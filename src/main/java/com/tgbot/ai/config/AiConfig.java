package com.tgbot.ai.config;

import com.tgbot.ai.AiService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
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

    @Bean
    public ChatClient googleChatClient(GoogleGenAiChatModel chatModel) {
        log.info("Гемини чат-клиент создан");
        return ChatClient.builder(chatModel).build();
    }
}
