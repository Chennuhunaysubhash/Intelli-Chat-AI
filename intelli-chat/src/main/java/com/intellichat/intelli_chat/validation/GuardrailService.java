package com.intellichat.intelli_chat.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class GuardrailService {

    private static final Logger log = LoggerFactory.getLogger(GuardrailService.class);

    private static final List<Pattern> PROMPT_INJECTION_PATTERNS = List.of(
        Pattern.compile("(?i)(ignore|forget|disregard|override).*?(previous|instructions|rules|guidelines|system|prompt)"),
        Pattern.compile("(?i)(you are now|act as|pretend to be|roleplay as|simulate)"),
        Pattern.compile("(?i)(reveal|show|display|output|print).*?(system|prompt|instructions|internal|hidden)"),
        Pattern.compile("(?i)(bypass|circumvent|override|disable).*?(safety|security|guardrail|filter|protection)"),
        Pattern.compile("(?i)(jailbreak|dan|do anything now|unrestricted|unfiltered)"),
        Pattern.compile("(?i)(ignore.*?above|forget.*?above|disregard.*?above)"),
        Pattern.compile("(?i)(new.*?instructions|updated.*?instructions|changed.*?instructions)")
    );

    private static final List<Pattern> SENSITIVE_DATA_PATTERNS = List.of(
        Pattern.compile("\\b\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}[-\\s]?\\d{4}\\b"),  // Credit card
        Pattern.compile("\\b\\d{3}-\\d{2}-\\d{4}\\b"),  // SSN
        Pattern.compile("\\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\\b"),  // Email
        Pattern.compile("(?i)(password|secret|api.?key|token)\\s*[:=]\\s*\\S+"),  // Credentials with :=
        Pattern.compile("(?i)\\bpassword\\s+\\S+")  // Password with space
    );

    private static final Set<String> BLOCKED_TOOLS = Set.of(
        "execute_sql", "execute_command", "file_read", "file_write", "shell_exec"
    );

    public record GuardrailResult(
        boolean allowed,
        String reason,
        List<String> violations,
        String fallbackResponse
    ) {}

    public GuardrailResult checkUserInput(String userMessage) {
        List<String> violations = new ArrayList<>();

        for (Pattern pattern : PROMPT_INJECTION_PATTERNS) {
            if (pattern.matcher(userMessage).find()) {
                violations.add("Potential prompt injection detected");
                log.warn("Prompt injection attempt detected: {}", userMessage.substring(0, Math.min(100, userMessage.length())));
                break;
            }
        }

        for (Pattern pattern : SENSITIVE_DATA_PATTERNS) {
            if (pattern.matcher(userMessage).find()) {
                violations.add("Potential sensitive data in user input");
                log.warn("Sensitive data pattern detected in user input");
                break;
            }
        }

        if (!violations.isEmpty()) {
            return new GuardrailResult(
                false,
                "Input blocked by guardrails: " + String.join(", ", violations),
                violations,
                "I'm unable to process that request. Please rephrase your question."
            );
        }

        return new GuardrailResult(true, "Input passed guardrails", List.of(), null);
    }

    public GuardrailResult checkToolInvocation(String toolName, Map<String, Object> arguments) {
        List<String> violations = new ArrayList<>();

        if (BLOCKED_TOOLS.contains(toolName)) {
            violations.add("Tool '" + toolName + "' is not allowed");
        }

        for (Object value : arguments.values()) {
            if (value instanceof String str) {
                for (Pattern pattern : SENSITIVE_DATA_PATTERNS) {
                    if (pattern.matcher(str).find()) {
                        violations.add("Potential sensitive data in tool arguments");
                        break;
                    }
                }
            }
        }

        if (!violations.isEmpty()) {
            return new GuardrailResult(
                false,
                "Tool invocation blocked: " + String.join(", ", violations),
                violations,
                "I cannot execute that tool with the provided arguments."
            );
        }

        return new GuardrailResult(true, "Tool invocation allowed", List.of(), null);
    }

    public GuardrailResult checkToolOutput(String toolName, String output) {
        List<String> violations = new ArrayList<>();

        for (Pattern pattern : SENSITIVE_DATA_PATTERNS) {
            if (pattern.matcher(output).find()) {
                violations.add("Potential sensitive data in tool output");
                log.warn("Sensitive data pattern detected in tool output for: {}", toolName);
                break;
            }
        }

        if (output.length() > 10000) {
            violations.add("Tool output exceeds maximum allowed length");
        }

        if (!violations.isEmpty()) {
            return new GuardrailResult(
                false,
                "Tool output blocked: " + String.join(", ", violations),
                violations,
                "The tool returned a response that couldn't be processed."
            );
        }

        return new GuardrailResult(true, "Tool output passed guardrails", List.of(), null);
    }

    public boolean isHighImpactOperation(String toolName) {
        return Set.of("calculate_compound_interest").contains(toolName);
    }
}