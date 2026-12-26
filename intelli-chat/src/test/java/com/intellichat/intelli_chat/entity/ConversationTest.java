package com.intellichat.intelli_chat.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ConversationTest {

    @Test
    void testConversationCreation() {
        String title = "Test Conversation";
        Conversation conversation = new Conversation(title);

        assertEquals(title, conversation.getTitle());
        assertNotNull(conversation.getMessages());
        assertTrue(conversation.getMessages().isEmpty());
    }

    @Test
    void testAddMessage() {
        Conversation conversation = new Conversation("Test");
        ChatMessage message = new ChatMessage(conversation, ChatMessage.MessageRole.USER, "Hello");

        conversation.addMessage(message);

        assertEquals(1, conversation.getMessages().size());
        assertEquals(message, conversation.getMessages().get(0));
        assertEquals(conversation, message.getConversation());
    }

    @Test
    void testRemoveMessage() {
        Conversation conversation = new Conversation("Test");
        ChatMessage message = new ChatMessage(conversation, ChatMessage.MessageRole.USER, "Hello");
        conversation.addMessage(message);

        conversation.removeMessage(message);

        assertTrue(conversation.getMessages().isEmpty());
        assertNull(message.getConversation());
    }

    @Test
    void testDefaultConstructor() {
        Conversation conversation = new Conversation();
        assertNull(conversation.getId());
        assertNull(conversation.getTitle());
        assertNotNull(conversation.getMessages());
        assertTrue(conversation.getMessages().isEmpty());
        assertNull(conversation.getCreatedAt());
        assertNull(conversation.getUpdatedAt());
    }

    @Test
    void testSettersAndGetters() {
        Conversation conversation = new Conversation();
        UUID id = UUID.randomUUID();
        String title = "Test";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now().plusHours(1);

        conversation.setId(id);
        conversation.setTitle(title);
        conversation.setCreatedAt(createdAt);
        conversation.setUpdatedAt(updatedAt);

        assertEquals(id, conversation.getId());
        assertEquals(title, conversation.getTitle());
        assertEquals(createdAt, conversation.getCreatedAt());
        assertEquals(updatedAt, conversation.getUpdatedAt());
    }
}