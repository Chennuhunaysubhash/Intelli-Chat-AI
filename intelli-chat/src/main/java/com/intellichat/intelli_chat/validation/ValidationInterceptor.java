package com.intellichat.intelli_chat.validation;

import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.service.ConversationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ValidationInterceptor {

    private static final Logger log = LoggerFactory.getLogger(ValidationInterceptor.class);

    private final ContextAnalyzer contextAnalyzer;
    private final ToolValidator toolValidator;
    private final GuardrailService guardrailService;
    private final ConversationService conversationService;

    private final Map<UUID, InterceptionContext> activeInterceptions = new ConcurrentHashMap<>();

    public ValidationInterceptor(ContextAnalyzer contextAnalyzer,
                                 ToolValidator toolValidator,
                                 GuardrailService guardrailService,
                                 ConversationService conversationService) {
        this.contextAnalyzer = contextAnalyzer;
        this.toolValidator = toolValidator;
        this.guardrailService = guardrailService;
        this.conversationService = conversationService;
    }

    public record InterceptionContext(
        UUID conversationId,
        String userMessage,
        ContextAnalyzer.AnalysisResult contextAnalysis,
        Map<String, Object> toolArguments,
        String toolName
    ) {}

    public record ValidationOutcome(
        boolean proceed,
        String toolName,
        Map<String, Object> validatedArguments,
        String fallbackMessage,
        List<String> warnings
    ) {}

    public ValidationOutcome intercept(UUID conversationId, String userMessage, String toolName, Map<String, Object> arguments) {
        log.debug("Intercepting tool call: {} for conversation: {}", toolName, conversationId);

        GuardrailService.GuardrailResult inputCheck = guardrailService.checkUserInput(userMessage);
        if (!inputCheck.allowed()) {
            log.warn("User input blocked by guardrails: {}", inputCheck.reason());
            return new ValidationOutcome(false, toolName, arguments, inputCheck.fallbackResponse(), List.of());
        }

        List<ChatMessage> history = conversationService.getConversationHistory(conversationId);
        ContextAnalyzer.AnalysisResult contextAnalysis = contextAnalyzer.analyze(userMessage, history);

        ToolValidator.ValidationResult validation = toolValidator.validate(toolName, arguments, contextAnalysis);
        if (!validation.valid()) {
            log.warn("Tool validation failed for {}: {}", toolName, validation.errors());
            String fallback = "I cannot execute that tool due to validation errors: " + String.join(", ", validation.errors());
            return new ValidationOutcome(false, toolName, arguments, fallback, validation.warnings());
        }

        GuardrailService.GuardrailResult toolCheck = guardrailService.checkToolInvocation(toolName, validation.validatedArgs());
        if (!toolCheck.allowed()) {
            log.warn("Tool invocation blocked by guardrails: {}", toolCheck.reason());
            return new ValidationOutcome(false, toolName, arguments, toolCheck.fallbackResponse(), List.of());
        }

        boolean requiresConfirmation = contextAnalysis.requiresConfirmation() || guardrailService.isHighImpactOperation(toolName);
        if (requiresConfirmation && !Boolean.TRUE.equals(arguments.get("confirmed"))) {
            log.info("High-impact operation requires confirmation: {}", toolName);
            return new ValidationOutcome(
                false,
                toolName,
                arguments,
                "This operation requires confirmation. Please confirm to proceed.",
                List.of("Confirmation required for: " + toolName)
            );
        }

        if (!validation.warnings().isEmpty()) {
            log.info("Tool validation warnings for {}: {}", toolName, validation.warnings());
        }

        return new ValidationOutcome(
            true,
            toolName,
            validation.validatedArgs(),
            null,
            validation.warnings()
        );
    }

    public ValidationOutcome checkOutput(UUID conversationId, String toolName, String output) {
        GuardrailService.GuardrailResult outputCheck = guardrailService.checkToolOutput(toolName, output);
        if (!outputCheck.allowed()) {
            log.warn("Tool output blocked by guardrails: {}", outputCheck.reason());
            return new ValidationOutcome(false, toolName, Map.of(), outputCheck.fallbackResponse(), List.of());
        }
        return new ValidationOutcome(true, toolName, Map.of(), null, List.of());
    }
}