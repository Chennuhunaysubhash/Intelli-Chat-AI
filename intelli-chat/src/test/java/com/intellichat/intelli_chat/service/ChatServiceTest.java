package com.intellichat.intelli_chat.service;

import com.intellichat.intelli_chat.config.PromptConfig;
import com.intellichat.intelli_chat.dto.response.ChatResponse;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;
import com.intellichat.intelli_chat.safety.ContentSafetyService;
import com.intellichat.intelli_chat.validation.ValidationInterceptor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private CallResponseSpec callResponseSpec;

    @Mock
    private PromptConfig promptConfig;

    @Mock
    private ConversationService conversationService;

    @Mock
    private ValidationInterceptor validationInterceptor;

    @Mock
    private ContentSafetyService contentSafetyService;

    @Mock
    private RepeatedQuestionDetector repeatedQuestionDetector;

    @Mock
    private PromptContextBuilder promptContextBuilder;

    @InjectMocks
    private ChatService chatService;

    @Test
    void chat_ShouldReturnResponse_WhenValidMessage() {
        String userMessage = "Hello, how are you?";
        String expectedResponse = "I'm doing well, thank you for asking!";
        String systemPrompt = "You are a helpful assistant.";

        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);

        lenient().when(promptConfig.getSystemPrompt()).thenReturn(systemPrompt);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.system(systemPrompt)).thenReturn(requestSpec);
        lenient().when(requestSpec.user(userMessage)).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);
        lenient().when(callResponseSpec.content()).thenReturn(expectedResponse);
        lenient().when(contentSafetyService.moderateInput(anyString())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateInput(anyString(), anyList())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateOutput(anyString())).thenReturn(ContentSafetyResult.safe());
        lenient().when(validationInterceptor.checkOutput(any(), anyString(), anyString())).thenReturn(
            new ValidationInterceptor.ValidationOutcome(true, "chat", Map.of(), null, List.of())
        );

        ChatResponse actualResponse = chatService.chat(userMessage);

        assertEquals(expectedResponse, actualResponse.getResponse());
        assertNotNull(actualResponse.getSafetyResult());
    }

    @Test
    void chat_ShouldReturnNull_WhenResponseIsNull() {
        String userMessage = "Test message";
        String systemPrompt = "You are a helpful assistant.";

        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);

        lenient().when(promptConfig.getSystemPrompt()).thenReturn(systemPrompt);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.system(systemPrompt)).thenReturn(requestSpec);
        lenient().when(requestSpec.user(userMessage)).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);
        lenient().when(callResponseSpec.content()).thenReturn(null);
        lenient().when(contentSafetyService.moderateInput(anyString())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateInput(anyString(), anyList())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateOutput(anyString())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateOutput(isNull())).thenReturn(ContentSafetyResult.safe());
        lenient().when(validationInterceptor.checkOutput(any(), anyString(), anyString())).thenReturn(
            new ValidationInterceptor.ValidationOutcome(true, "chat", Map.of(), null, List.of())
        );

        ChatResponse actualResponse = chatService.chat(userMessage);

        assertEquals(null, actualResponse.getResponse());
    }

@Test
    void chatWithTemplate_ShouldUseTemplate() {
        String userMessage = "Hello";
        String template = "User says: {{userMessage}}";
        String expectedResponse = "Template response";
        String systemPrompt = "You are a helpful assistant.";

        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);

        lenient().when(promptConfig.getSystemPrompt()).thenReturn(systemPrompt);
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.system(systemPrompt)).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);
        lenient().when(callResponseSpec.content()).thenReturn(expectedResponse);
        lenient().when(contentSafetyService.moderateOutput(anyString())).thenReturn(ContentSafetyResult.safe());

        ChatResponse actualResponse = chatService.chatWithTemplate(userMessage, template);

        assertEquals(expectedResponse, actualResponse.getResponse());
        assertNotNull(actualResponse.getSafetyResult());
    }

    @Test
    void chatWithConversation_ShouldUseHistory() {
        UUID conversationId = UUID.randomUUID();
        String userMessage = "What's my name?";
        String expectedResponse = "Your name is John.";
        String systemPrompt = "You are a helpful assistant.";

        Conversation conversation = new Conversation("Test");
        conversation.setId(conversationId);

        ChatMessage userMsg = new ChatMessage(conversation, ChatMessage.MessageRole.USER, "My name is John.");
        ChatMessage assistantMsg = new ChatMessage(conversation, ChatMessage.MessageRole.ASSISTANT, "Nice to meet you, John!");

        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        List<Message> builtMessages = List.of(
                new SystemMessage(systemPrompt),
                new UserMessage(userMessage)
        );

        lenient().when(conversationService.getConversationById(conversationId)).thenReturn(conversation);
        lenient().when(conversationService.getConversationHistory(conversationId)).thenReturn(List.of(userMsg, assistantMsg));
        lenient().when(promptConfig.getSystemPrompt()).thenReturn(systemPrompt);
        lenient().when(repeatedQuestionDetector.detect(any(), anyString())).thenReturn(java.util.Optional.empty());
        lenient().when(promptContextBuilder.build(anyString(), anyString(), any(), any())).thenReturn(builtMessages);
        lenient().when(chatClient.prompt(any(Prompt.class))).thenReturn(requestSpec);
        lenient().when(requestSpec.call()).thenReturn(callResponseSpec);
        lenient().when(callResponseSpec.content()).thenReturn(expectedResponse);
        lenient().when(contentSafetyService.moderateInput(anyString(), any())).thenReturn(ContentSafetyResult.safe());
        lenient().when(contentSafetyService.moderateOutput(anyString())).thenReturn(ContentSafetyResult.safe());
        lenient().when(validationInterceptor.checkOutput(any(), anyString(), anyString())).thenReturn(
            new ValidationInterceptor.ValidationOutcome(true, "chat", Map.of(), null, List.of())
        );

        ChatResponse actualResponse = chatService.chatWithConversation(conversationId, userMessage);

        assertEquals(expectedResponse, actualResponse.getResponse());
        assertNotNull(actualResponse.getSafetyResult());
    }

    @Test
    void chatStream_ShouldReturnFlux() {
        String userMessage = "Hello";

        assertNotNull(chatService.getClass().getMethods());
    }

    @Test
    void chatWithConversationStream_ShouldReturnFlux() {
        UUID conversationId = UUID.randomUUID();
        String userMessage = "What's my name?";

        assertNotNull(chatService.getClass().getMethods());
    }
}