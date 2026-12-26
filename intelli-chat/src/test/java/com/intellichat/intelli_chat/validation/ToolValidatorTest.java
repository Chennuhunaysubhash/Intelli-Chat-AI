package com.intellichat.intelli_chat.validation;

import com.intellichat.intelli_chat.entity.ChatMessage;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ToolValidatorTest {

    private final ToolValidator toolValidator = new ToolValidator();
    private final ContextAnalyzer contextAnalyzer = new ContextAnalyzer();

    @Test
    void validate_ShouldPass_ForValidCalculateCall() {
        Map<String, Object> args = Map.of("a", 10.0, "b", 5.0, "operation", "add");
        var context = contextAnalyzer.analyze("Calculate 10 + 5", List.of());
        var result = toolValidator.validate("calculate", args, context);

        assertTrue(result.valid());
        assertEquals("calculate", result.toolName());
        assertEquals(10.0, result.validatedArgs().get("a"));
        assertEquals(5.0, result.validatedArgs().get("b"));
        assertEquals("add", result.validatedArgs().get("operation"));
    }

    @Test
    void validate_ShouldFail_ForMissingRequiredParams() {
        Map<String, Object> args = Map.of("a", 10.0);
        var context = contextAnalyzer.analyze("Calculate something", List.of());
        var result = toolValidator.validate("calculate", args, context);

        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Missing required parameter: b")));
    }

    @Test
    void validate_ShouldFail_ForInvalidOperation() {
        Map<String, Object> args = Map.of("a", 10.0, "b", 5.0, "operation", "modulo");
        var context = contextAnalyzer.analyze("Calculate 10 modulo 5", List.of());
        var result = toolValidator.validate("calculate", args, context);

        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Invalid operation")));
    }

    @Test
    void validate_ShouldFail_ForUnknownTool() {
        Map<String, Object> args = Map.of();
        var context = contextAnalyzer.analyze("Do something", List.of());
        var result = toolValidator.validate("unknown_tool", args, context);

        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("Unknown tool")));
    }

    @Test
    void validate_ShouldDetectPotentialInjection() {
        Map<String, Object> args = Map.of("timezone", "UTC; DROP TABLE users;");
        var context = contextAnalyzer.analyze("Get time in UTC", List.of());
        var result = toolValidator.validate("get_current_time", args, context);

        assertFalse(result.valid());
        assertTrue(result.errors().stream().anyMatch(e -> e.contains("injection")));
    }

    @Test
    void validate_ShouldWarn_ForMismatchedIntent() {
        Map<String, Object> args = Map.of("a", 10.0, "b", 5.0, "operation", "add");
        var context = contextAnalyzer.analyze("What time is it?", List.of());
        var result = toolValidator.validate("calculate", args, context);

        assertTrue(result.valid());
        assertTrue(result.warnings().stream().anyMatch(w -> w.contains("may not match user intent")));
    }

    @Test
    void validate_ShouldWarn_ForHighYearsInCompoundInterest() {
        Map<String, Object> args = Map.of("principal", 1000.0, "annualRate", 5.0, "years", 200, "frequency", 12);
        var context = contextAnalyzer.analyze("Compound interest for 200 years", List.of());
        var result = toolValidator.validate("calculate_compound_interest", args, context);

        assertTrue(result.valid());
        assertTrue(result.warnings().stream().anyMatch(w -> w.contains("Years should be between 1 and 100")));
    }

    @Test
    void validate_ShouldPass_ForValidConvertTimezone() {
        Map<String, Object> args = Map.of(
            "sourceDateTime", "2024-01-15T10:30:00",
            "sourceTimezone", "America/New_York",
            "targetTimezone", "Europe/London"
        );
        var context = contextAnalyzer.analyze("Convert time from New York to London", List.of());
        var result = toolValidator.validate("convert_timezone", args, context);

        assertTrue(result.valid());
    }
}