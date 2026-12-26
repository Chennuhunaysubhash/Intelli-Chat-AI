package com.intellichat.intelli_chat.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IntelliChat API")
                        .description("""
                            IntelliChat is an AI-powered chat application built with Spring Boot, Spring AI, NVIDIA NIM, and PostgreSQL.
                            
                            ## Features
                            * **Basic Chat**: Send messages to NVIDIA Nemotron 3 Ultra model
                            * **Conversation Management**: Create, list, retrieve, and delete conversations
                            * **Context-Aware Chat**: Chat with conversation history and context
                            * **Streaming Responses**: Server-Sent Events (SSE) for real-time responses
                            * **Tool Calling**: Date/time and calculator tools via Spring AI
                            * **Content Safety**: 14-category content moderation (input/output)
                            * **Context-Aware Validation**: Intent detection, tool validation, guardrails
                            
                            ## Authentication
                            Currently no authentication required. API keys are managed via environment variables.
                            
                            ## Rate Limits
                            No explicit rate limits, but NVIDIA NIM may have its own limits.
                            """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("IntelliChat Team")
                                .email("support@intellichat.example"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .tags(List.of(
                        new Tag().name("Chat").description("AI chat endpoints (basic, streaming, conversation)"),
                        new Tag().name("Conversations").description("Conversation management (CRUD, history)"),
                        new Tag().name("Tools").description("Tool calling endpoints (date/time, calculator)"),
                        new Tag().name("Validation").description("Context-aware validation and guardrails"),
                        new Tag().name("Safety").description("Content safety and moderation")
                ))
                .components(new Components()
                        .addSecuritySchemes("apiKey", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-API-Key")
                                .description("API Key for authentication (optional)"))
                )
                .addSecurityItem(new SecurityRequirement().addList("apiKey"));
    }
}