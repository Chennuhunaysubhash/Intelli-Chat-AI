package com.intellichat.intelli_chat.config;

import com.intellichat.intelli_chat.tool.CalculatorTools;
import com.intellichat.intelli_chat.tool.DateTimeTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, DateTimeTools dateTimeTools, CalculatorTools calculatorTools) {
        return builder
                .defaultTools(dateTimeTools, calculatorTools)
                .build();
    }
}