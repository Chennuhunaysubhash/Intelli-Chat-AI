package com.intellichat.intelli_chat.service;

import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.repository.ConversationRepository;
import com.intellichat.intelli_chat.repository.ChatMessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConversationServiceTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @InjectMocks
    private ConversationService conversationService;

    @Test
    void createConversation_ShouldSaveAndReturnConversation() {
        String title = "Test Conversation";
        Conversation savedConversation = new Conversation(title);
        savedConversation.setId(UUID.randomUUID());

        when(conversationRepository.save(any(Conversation.class))).thenReturn(savedConversation);

        Conversation result = conversationService.createConversation(title);

        assertNotNull(result);
        assertEquals(title, result.getTitle());
        verify(conversationRepository).save(any(Conversation.class));
    }

    @Test
    void getAllConversations_ShouldReturnList() {
        List<Conversation> conversations = List.of(new Conversation("Conv 1"), new Conversation("Conv 2"));
        when(conversationRepository.findAllWithMessages()).thenReturn(conversations);

        List<Conversation> result = conversationService.getAllConversations();

        assertEquals(2, result.size());
        verify(conversationRepository).findAllWithMessages();
    }

    @Test
    void getConversationById_ShouldReturnConversation() {
        UUID id = UUID.randomUUID();
        Conversation conversation = new Conversation("Test");
        conversation.setId(id);

        when(conversationRepository.findByIdWithMessages(id)).thenReturn(Optional.of(conversation));

        Conversation result = conversationService.getConversationById(id);

        assertEquals(id, result.getId());
        verify(conversationRepository).findByIdWithMessages(id);
    }

    @Test
    void getConversationById_ShouldThrowException_WhenNotFound() {
        UUID id = UUID.randomUUID();
        when(conversationRepository.findByIdWithMessages(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> conversationService.getConversationById(id));
    }

    @Test
    void deleteConversation_ShouldDeleteMessagesAndConversation() {
        UUID id = UUID.randomUUID();
        when(conversationRepository.existsById(id)).thenReturn(true);

        conversationService.deleteConversation(id);

        verify(chatMessageRepository).deleteByConversationId(id);
        verify(conversationRepository).deleteById(id);
    }

    @Test
    void deleteConversation_ShouldThrowException_WhenNotFound() {
        UUID id = UUID.randomUUID();
        when(conversationRepository.existsById(id)).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> conversationService.deleteConversation(id));
    }

    @Test
    void addMessage_ShouldAddMessageToConversation() {
        UUID conversationId = UUID.randomUUID();
        Conversation conversation = new Conversation("Test");
        conversation.setId(conversationId);

        when(conversationRepository.findByIdWithMessages(conversationId)).thenReturn(Optional.of(conversation));
        when(chatMessageRepository.save(any(ChatMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Conversation result = conversationService.addMessage(conversationId, ChatMessage.MessageRole.USER, "Hello");

        assertEquals(1, result.getMessages().size());
        assertEquals("Hello", result.getMessages().get(0).getContent());
        verify(chatMessageRepository).save(any(ChatMessage.class));
        verify(conversationRepository).save(conversation);
    }

    @Test
    void getConversationHistory_ShouldReturnMessages() {
        UUID conversationId = UUID.randomUUID();
        List<ChatMessage> messages = List.of(
                new ChatMessage(new Conversation(), ChatMessage.MessageRole.USER, "Hello"),
                new ChatMessage(new Conversation(), ChatMessage.MessageRole.ASSISTANT, "Hi there!")
        );

        when(chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId)).thenReturn(messages);

        List<ChatMessage> result = conversationService.getConversationHistory(conversationId);

        assertEquals(2, result.size());
        verify(chatMessageRepository).findByConversationIdOrderByCreatedAtAsc(conversationId);
    }
}