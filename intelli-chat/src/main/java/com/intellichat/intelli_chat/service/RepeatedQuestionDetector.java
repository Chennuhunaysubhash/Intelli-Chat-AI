package com.intellichat.intelli_chat.service;

import com.intellichat.intelli_chat.entity.ChatMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RepeatedQuestionDetector {

    public Optional<RepeatedQuestionMatch> detect(List<ChatMessage> history, String currentQuestion) {
        if (history == null || history.isEmpty() || currentQuestion == null) {
            return Optional.empty();
        }

        String normalizedCurrent = normalize(currentQuestion);

        for (int i = 0; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            if (msg.getRole() == ChatMessage.MessageRole.USER) {
                String normalizedHistory = normalize(msg.getContent());
                if (normalizedHistory.equals(normalizedCurrent)) {
                    ChatMessage assistantAnswer = findAssistantAnswer(history, i);
                    return Optional.of(new RepeatedQuestionMatch(
                            msg.getContent(),
                            assistantAnswer != null ? assistantAnswer.getContent() : null,
                            msg.getCreatedAt()
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private String normalize(String text) {
        return text.trim().toLowerCase();
    }

    private ChatMessage findAssistantAnswer(List<ChatMessage> history, int userMessageIndex) {
        for (int i = userMessageIndex + 1; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            if (msg.getRole() == ChatMessage.MessageRole.ASSISTANT) {
                return msg;
            }
        }
        return null;
    }

    public record RepeatedQuestionMatch(
            String previousQuestion,
            String previousAnswer,
            java.time.LocalDateTime askedAt
    ) {}
}