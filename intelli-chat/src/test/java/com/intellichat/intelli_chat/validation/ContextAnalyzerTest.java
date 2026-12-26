package com.intellichat.intelli_chat.validation;

import com.intellichat.intelli_chat.entity.ChatMessage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ContextAnalyzerTest {

    private final ContextAnalyzer contextAnalyzer = new ContextAnalyzer();

    @Test
    void analyze_ShouldIdentifyDatetimeIntent() {
        String message = "What time is it in New York?";
        var result = contextAnalyzer.analyze(message, List.of());

        assertEquals("datetime_query", result.userIntent());
        assertTrue(result.referencedTools().contains("get_current_time"));
    }

    @Test
    void analyze_ShouldIdentifyTimezoneConversionIntent() {
        String message = "Convert 2024-01-15 10:00 from New York to London";
        var result = contextAnalyzer.analyze(message, List.of());

        assertEquals("timezone_conversion", result.userIntent());
        assertTrue(result.referencedTools().contains("convert_timezone"));
    }

    @Test
    void analyze_ShouldIdentifyMathIntent() {
        String message = "Calculate 10 + 5";
        var result = contextAnalyzer.analyze(message, List.of());

        assertEquals("math_calculation", result.userIntent());
        assertTrue(result.referencedTools().contains("calculate"));
    }

    @Test
    void analyze_ShouldIdentifyPercentageIntent() {
        String message = "What is 15% of 100?";
        var result = contextAnalyzer.analyze(message, List.of());

        assertEquals("math_calculation", result.userIntent());
        assertTrue(result.referencedTools().contains("calculate_percentage"));
    }

    @Test
    void analyze_ShouldExtractNumbers() {
        String message = "Calculate 10 plus 5";
        var result = contextAnalyzer.analyze(message, List.of());

        assertTrue(result.entities().containsKey("numbers"));
        List<?> numbers = (List<?>) result.entities().get("numbers");
        assertTrue(numbers.contains(10.0));
        assertTrue(numbers.contains(5.0));
    }

    @Test
    void analyze_ShouldDetectFollowUp() {
        List<ChatMessage> history = List.of(
            new ChatMessage(null, ChatMessage.MessageRole.USER, "What time is it in New York?"),
            new ChatMessage(null, ChatMessage.MessageRole.ASSISTANT, "It's 10:00 AM")
        );
        String message = "What about London?";
        var result = contextAnalyzer.analyze(message, history);

        assertTrue(result.isFollowUp());
    }

    @Test
    void analyze_ShouldNotDetectFollowUp_ForFirstMessage() {
        String message = "What time is it?";
        var result = contextAnalyzer.analyze(message, List.of());

        assertFalse(result.isFollowUp());
    }
}