package com.intellichat.intelli_chat.config;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PromptConfig {

    @Value("${app.prompt.system:You are a helpful AI assistant.}")
    private String systemPrompt;

    @Value("${app.prompt.temperature:0.3}")
    private double temperature;

    @Value("${app.prompt.max-tokens:2048}")
    private int maxTokens;

    @Value("${app.prompt.max-history-messages:10}")
    private int maxHistoryMessages;

    @Bean
    public PromptTemplate systemPromptTemplate() {
        return new PromptTemplate(systemPrompt);
    }

    @Bean
    public PromptTemplate userPromptTemplate() {
        return new PromptTemplate("{{userMessage}}");
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getMaxTokens() {
        return maxTokens;
    }

    public int getMaxHistoryMessages() {
        return maxHistoryMessages;
    }
}