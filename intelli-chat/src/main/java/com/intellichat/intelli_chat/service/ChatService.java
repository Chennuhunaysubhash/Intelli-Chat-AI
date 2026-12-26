package com.intellichat.intelli_chat.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellichat.intelli_chat.config.PromptConfig;
import com.intellichat.intelli_chat.dto.response.ChatResponse;
import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.exception.AiServiceException;
import com.intellichat.intelli_chat.exception.ResourceNotFoundException;
import com.intellichat.intelli_chat.safety.ContentSafetyException;
import com.intellichat.intelli_chat.safety.ContentSafetyService;
import com.intellichat.intelli_chat.validation.ValidationInterceptor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Service;
import org.reactivestreams.Subscription;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeoutException;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private final ChatClient chatClient;
    private final PromptConfig promptConfig;
    private final ConversationService conversationService;
    private final ValidationInterceptor validationInterceptor;
    private final ContentSafetyService contentSafetyService;
    private final RepeatedQuestionDetector repeatedQuestionDetector;
    private final PromptContextBuilder promptContextBuilder;

    // Track active streaming requests by conversationId for cancellation
    private final Map<UUID, Subscription> activeStreams = new ConcurrentHashMap<>();

    public ChatService(ChatClient chatClient, PromptConfig promptConfig,
                       ConversationService conversationService,
                       ValidationInterceptor validationInterceptor,
                       ContentSafetyService contentSafetyService,
                       RepeatedQuestionDetector repeatedQuestionDetector,
                       PromptContextBuilder promptContextBuilder) {
        this.chatClient = chatClient;
        this.promptConfig = promptConfig;
        this.conversationService = conversationService;
        this.validationInterceptor = validationInterceptor;
        this.contentSafetyService = contentSafetyService;
        this.repeatedQuestionDetector = repeatedQuestionDetector;
        this.promptContextBuilder = promptContextBuilder;
    }

    /**
     * Cancel an active streaming request for a conversation.
     * Called when user clicks "Stop" button.
     */
    public void cancelStream(UUID conversationId) {
        Subscription subscription = activeStreams.remove(conversationId);
        if (subscription != null) {
            subscription.cancel();
            log.info("Cancelled active stream for conversation: {}", conversationId);
        }
    }

    /**
     * Check if a conversation has an active streaming request.
     */
    public boolean hasActiveStream(UUID conversationId) {
        Subscription subscription = activeStreams.get(conversationId);
        return subscription != null;
    }

    public ChatResponse chat(String message) {
        // Input content moderation
        var inputSafetyResult = contentSafetyService.moderateInput(message);
        if (!inputSafetyResult.isSafe()) {
            log.warn("User input blocked by content safety: {}", inputSafetyResult.getReason());
            return new ChatResponse(inputSafetyResult.getFallbackResponse(), inputSafetyResult);
        }

        String systemPrompt = promptConfig.getSystemPrompt();
        try {
            String response = callWithTimeout(() -> chatClient.prompt()
                    .system(systemPrompt)
                    .user(message)
                    .call()
                    .content());

            // Output content moderation
            var outputSafety = contentSafetyService.moderateOutput(response);
            if (!outputSafety.isSafe()) {
                log.warn("AI response blocked by content safety: {}", outputSafety.getReason());
                return new ChatResponse(outputSafety.getFallbackResponse(), outputSafety);
            }

            return new ChatResponse(response, outputSafety);
        } catch (Exception e) {
            throw handleAiException(e, "chat");
        }
    }

    public Flux<String> chatStream(String message) {
        // Input content moderation
        var safetyResult = contentSafetyService.moderateInput(message);
        if (!safetyResult.isSafe()) {
            log.warn("User input blocked by content safety: {}", safetyResult.getReason());
            return Flux.just(safetyResult.getFallbackResponse());
        }

        String systemPrompt = promptConfig.getSystemPrompt();
        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .stream()
                .content()
                .onErrorResume(e -> {
                    log.error("Streaming chat error: {}", e.getMessage());
                    return Flux.error(handleAiException(e, "chatStream"));
                });
    }

    public ChatResponse chatWithConversation(UUID conversationId, String message) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            throw new ResourceNotFoundException("Conversation", "id", conversationId);
        }

        List<ChatMessage> history = conversationService.getConversationHistory(conversationId);

        // Input content moderation with conversation history for context-aware analysis
        var inputSafetyResult = contentSafetyService.moderateInput(message, history);
        if (!inputSafetyResult.isSafe()) {
            log.warn("User input blocked by content safety: {}", inputSafetyResult.getReason());
            return new ChatResponse(inputSafetyResult.getFallbackResponse(), inputSafetyResult);
        }

        var repeatedMatch = repeatedQuestionDetector.detect(history, message);
        if (repeatedMatch.isPresent()) {
            log.info("Repeated question detected in conversation {}: {}", conversationId, message);
        }

        List<Message> messages = promptContextBuilder.build(
                promptConfig.getSystemPrompt(),
                message,
                history,
                repeatedMatch.orElse(null)
        );

        Prompt prompt = new Prompt(messages);

        // Use Mono for cancellation support with persistence and output moderation
        String response;
        try {
            response = Mono.fromCallable(() -> {
                    String resp = callWithTimeout(() -> chatClient.prompt(prompt).call().content());
                    return resp;
                })
                .doOnCancel(() -> log.info("Non-streaming request cancelled for conversation: {}", conversationId))
                .block();
        } catch (Exception e) {
            throw handleAiException(e, "chatWithConversation");
        }

        // Output content moderation
        var outputSafety = contentSafetyService.moderateOutput(response);
        if (!outputSafety.isSafe()) {
            log.warn("AI response blocked by content safety: {}", outputSafety.getReason());
            return new ChatResponse(outputSafety.getFallbackResponse(), outputSafety);
        }

        ValidationInterceptor.ValidationOutcome outputCheck = validationInterceptor.checkOutput(conversationId, "chat", response);
        if (!outputCheck.proceed()) {
            return new ChatResponse(outputCheck.fallbackMessage(), ContentSafetyResult.unsafe(
                    ContentSafetyResult.ContentCategory.OTHER_HARMFUL,
                    outputCheck.fallbackMessage(),
                    1.0,
                    outputCheck.fallbackMessage()
            ));
        }

        // PERSIST TO DATABASE
        conversationService.addMessage(conversationId, ChatMessage.MessageRole.USER, message);
        conversationService.addMessage(conversationId, ChatMessage.MessageRole.ASSISTANT, response);

        return new ChatResponse(response, outputSafety);
    }

    public Flux<String> chatWithConversationStream(UUID conversationId, String message) {
        Conversation conversation = conversationService.getConversationById(conversationId);
        if (conversation == null) {
            throw new ResourceNotFoundException("Conversation", "id", conversationId);
        }

        List<ChatMessage> history = conversationService.getConversationHistory(conversationId);

        // Input content moderation with conversation history for context-aware analysis
        var safetyResult = contentSafetyService.moderateInput(message, history);
        if (!safetyResult.isSafe()) {
            log.warn("User input blocked by content safety: {}", safetyResult.getReason());
            return Flux.just(safetyResult.getFallbackResponse());
        }

        var repeatedMatch = repeatedQuestionDetector.detect(history, message);
        if (repeatedMatch.isPresent()) {
            log.info("Repeated question detected in conversation {}: {}", conversationId, message);
        }

        List<Message> messages = promptContextBuilder.build(
                promptConfig.getSystemPrompt(),
                message,
                history,
                repeatedMatch.orElse(null)
        );

        Prompt prompt = new Prompt(messages);
        Flux<String> responseStream = chatClient.prompt(prompt).stream().content()
                .timeout(Duration.ofSeconds(160));  // Prevent hanging on NVIDIA API stalls

        StringBuilder fullResponse = new StringBuilder();
        return responseStream
                .doOnSubscribe(subscription -> {
                    // Track active stream for cancellation
                    activeStreams.put(conversationId, subscription);
                })
                .doOnNext(chunk -> fullResponse.append(chunk))
                .doOnComplete(() -> {
                    String fullResponseStr = fullResponse.toString();

                    // Output content moderation
                    var outputSafety = contentSafetyService.moderateOutput(fullResponseStr);
                    if (!outputSafety.isSafe()) {
                        log.warn("Streaming response blocked by content safety: {}", outputSafety.getReason());
                        return;
                    }

                    ValidationInterceptor.ValidationOutcome outputCheck = validationInterceptor.checkOutput(conversationId, "chat", fullResponseStr);
                    if (outputCheck.proceed()) {
                        conversationService.addMessage(conversationId, ChatMessage.MessageRole.USER, message);
                        conversationService.addMessage(conversationId, ChatMessage.MessageRole.ASSISTANT, fullResponseStr);
                    }
                })
                .doFinally(signal -> {
                    // Cleanup on completion, error, or cancellation
                    activeStreams.remove(conversationId);
                })
                .onErrorResume(e -> {
                    log.error("Conversation streaming error: {}", e.getMessage());
                    return Flux.error(handleAiException(e, "chatWithConversationStream"));
                });
    }

    public ChatResponse chatWithTemplate(String message, String template) {
        PromptTemplate promptTemplate = new PromptTemplate(template);
        promptTemplate.add("userMessage", message);
        try {
            String response = callWithTimeout(() -> chatClient.prompt()
                    .system(promptConfig.getSystemPrompt())
                    .user(promptTemplate.render())
                    .call()
                    .content());

            // Output content moderation
            var outputSafety = contentSafetyService.moderateOutput(response);
            if (!outputSafety.isSafe()) {
                log.warn("AI response blocked by content safety: {}", outputSafety.getReason());
                return new ChatResponse(outputSafety.getFallbackResponse(), outputSafety);
            }

            return new ChatResponse(response, outputSafety);
        } catch (Exception e) {
            throw handleAiException(e, "chatWithTemplate");
        }
    }

    public <T> T chatStructured(String message, Class<T> responseType) {
        String systemPrompt = promptConfig.getSystemPrompt() + " Respond only with valid JSON matching the expected structure.";
        try {
            String content = callWithTimeout(() -> chatClient.prompt()
                    .system(systemPrompt)
                    .user(message)
                    .call()
                    .content());

            // Output content moderation
            var outputSafety = contentSafetyService.moderateOutput(content);
            if (!outputSafety.isSafe()) {
                log.warn("AI response blocked by content safety: {}", outputSafety.getReason());
                throw new ContentSafetyException(contentSafetyService.moderateOutput(content));
            }

            return new ObjectMapper().readValue(content, responseType);
        } catch (Exception e) {
            throw handleAiException(e, "chatStructured");
        }
    }

    public ValidationInterceptor.ValidationOutcome validateToolInvocation(UUID conversationId, String userMessage, String toolName, Map<String, Object> arguments) {
        return validationInterceptor.intercept(conversationId, userMessage, toolName, arguments);
    }

    private String callWithTimeout(Callable<String> supplier) {
        return Mono.fromCallable(supplier)
                .timeout(Duration.ofSeconds(300))
                .onErrorMap(TimeoutException.class, e -> new AiServiceException(
                        "Request timed out after 300 seconds", "NVIDIA_NIM", "TIMEOUT", e))
                .block();
    }

    private RuntimeException handleAiException(Throwable e, String operation) {
        log.error("AI service error in {}: {}", operation, e.getMessage(), e);

        if (e instanceof AiServiceException) {
            return (AiServiceException) e;
        }

        if (e instanceof TimeoutException) {
            return new AiServiceException(
                    "Request timed out", "NVIDIA_NIM", "TIMEOUT", e);
        }

        if (e instanceof ContentSafetyException) {
            return (RuntimeException) e;
        }

        String errorCode = determineErrorCode(e);
        return new AiServiceException(
                "AI service error: " + e.getMessage(),
                "NVIDIA_NIM",
                errorCode,
                e);
    }

    private String determineErrorCode(Throwable e) {
        String message = e.getMessage();
        if (message == null) {
            return "UNKNOWN_ERROR";
        }

        String lowerMessage = message.toLowerCase();
        if (lowerMessage.contains("unauthorized") || lowerMessage.contains("401")) {
            return "UNAUTHORIZED";
        }
        if (lowerMessage.contains("rate limit") || lowerMessage.contains("429")) {
            return "RATE_LIMITED";
        }
        if (lowerMessage.contains("timeout") || lowerMessage.contains("timed out")) {
            return "TIMEOUT";
        }
        if (lowerMessage.contains("connection") || lowerMessage.contains("connect")) {
            return "CONNECTION_ERROR";
        }
        return "PROVIDER_ERROR";
    }
}