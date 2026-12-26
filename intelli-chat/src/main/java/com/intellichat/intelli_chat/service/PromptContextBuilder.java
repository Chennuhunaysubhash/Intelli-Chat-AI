package com.intellichat.intelli_chat.service;

import com.intellichat.intelli_chat.config.PromptConfig;
import com.intellichat.intelli_chat.entity.ChatMessage;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PromptContextBuilder {

    private static final String REPEATED_QUESTION_INSTRUCTION = """
            The user has asked this question before in this conversation.
            Previous question: "%s"
            Previous answer: "%s"
            
            Use the previous interaction as context. Provide a fresh, helpful response.
            You may clarify, expand, simplify, or correct the earlier answer when appropriate.
            Do not repeat the previous answer verbatim unless that is the best response.
            """;

    private final PromptConfig promptConfig;

    public PromptContextBuilder(PromptConfig promptConfig) {
        this.promptConfig = promptConfig;
    }

    public List<Message> build(String systemPrompt, String currentQuestion,
                               List<ChatMessage> history,
                               RepeatedQuestionDetector.RepeatedQuestionMatch repeatedMatch,
                               int maxHistoryMessages) {
        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(systemPrompt));

        if (repeatedMatch != null) {
            String instruction = String.format(REPEATED_QUESTION_INSTRUCTION,
                    repeatedMatch.previousQuestion(),
                    repeatedMatch.previousAnswer() != null ? repeatedMatch.previousAnswer() : "No previous answer found");
            messages.add(new SystemMessage(instruction));
        }

        List<ChatMessage> relevantHistory = selectRelevantHistory(history, repeatedMatch, maxHistoryMessages);

        for (ChatMessage msg : relevantHistory) {
            switch (msg.getRole()) {
                case USER -> messages.add(new UserMessage(msg.getContent()));
                case ASSISTANT -> messages.add(new AssistantMessage(msg.getContent()));
                case SYSTEM -> messages.add(new SystemMessage(msg.getContent()));
            }
        }

        messages.add(new UserMessage(currentQuestion));
        return messages;
    }

    private List<ChatMessage> selectRelevantHistory(List<ChatMessage> history,
                                                     RepeatedQuestionDetector.RepeatedQuestionMatch repeatedMatch,
                                                     int maxMessages) {
        if (history == null || history.isEmpty()) {
            return List.of();
        }

        if (repeatedMatch == null) {
            return takeLastN(history, maxMessages);
        }

        int repeatedIndex = findMessageIndex(history, repeatedMatch.previousQuestion());
        if (repeatedIndex == -1) {
            return takeLastN(history, maxMessages);
        }

        List<ChatMessage> relevant = new ArrayList<>();

        int contextStart = Math.max(0, repeatedIndex - 2);
        for (int i = contextStart; i <= repeatedIndex; i++) {
            relevant.add(history.get(i));
        }

        int assistantIndex = findAssistantAnswerIndex(history, repeatedIndex);
        if (assistantIndex != -1 && assistantIndex > repeatedIndex) {
            relevant.add(history.get(assistantIndex));
        }

        int remaining = maxMessages - relevant.size();
        if (remaining > 0) {
            int recentStart = Math.max(relevant.size(), history.size() - remaining);
            for (int i = recentStart; i < history.size(); i++) {
                if (!relevant.contains(history.get(i))) {
                    relevant.add(history.get(i));
                }
            }
        }

        return relevant;
    }

    private int findMessageIndex(List<ChatMessage> history, String question) {
        String normalized = question.trim().toLowerCase();
        for (int i = 0; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            if (msg.getRole() == ChatMessage.MessageRole.USER &&
                    msg.getContent().trim().toLowerCase().equals(normalized)) {
                return i;
            }
        }
        return -1;
    }

    private int findAssistantAnswerIndex(List<ChatMessage> history, int userMessageIndex) {
        for (int i = userMessageIndex + 1; i < history.size(); i++) {
            if (history.get(i).getRole() == ChatMessage.MessageRole.ASSISTANT) {
                return i;
            }
        }
        return -1;
    }

    private List<ChatMessage> takeLastN(List<ChatMessage> history, int n) {
        int start = Math.max(0, history.size() - n);
        return history.subList(start, history.size());
    }

    public List<Message> build(String systemPrompt, String currentQuestion,
                               List<ChatMessage> history,
                               RepeatedQuestionDetector.RepeatedQuestionMatch repeatedMatch) {
        return build(systemPrompt, currentQuestion, history, repeatedMatch, promptConfig.getMaxHistoryMessages());
    }
}