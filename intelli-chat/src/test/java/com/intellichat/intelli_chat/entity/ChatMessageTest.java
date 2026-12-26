package com.intellichat.intelli_chat.entity;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ChatMessageTest {

    @Test
    void testChatMessageCreation() {
        Conversation conversation = new Conversation("Test");
        ChatMessage.MessageRole role = ChatMessage.MessageRole.USER;
        String content = "Hello, world!";

        ChatMessage message = new ChatMessage(conversation, role, content);

        assertEquals(conversation, message.getConversation());
        assertEquals(role, message.getRole());
        assertEquals(content, message.getContent());
    }

    @Test
    void testMessageRoleEnum() {
        assertEquals(ChatMessage.MessageRole.USER, ChatMessage.MessageRole.valueOf("USER"));
        assertEquals(ChatMessage.MessageRole.ASSISTANT, ChatMessage.MessageRole.valueOf("ASSISTANT"));
        assertEquals(ChatMessage.MessageRole.SYSTEM, ChatMessage.MessageRole.valueOf("SYSTEM"));
    }

    @Test
    void testDefaultConstructor() {
        ChatMessage message = new ChatMessage();
        assertNull(message.getId());
        assertNull(message.getConversation());
        assertNull(message.getRole());
        assertNull(message.getContent());
        assertNull(message.getCreatedAt());
    }

    @Test
    void testSettersAndGetters() {
        ChatMessage message = new ChatMessage();
        UUID id = UUID.randomUUID();
        Conversation conversation = new Conversation("Test");
        ChatMessage.MessageRole role = ChatMessage.MessageRole.ASSISTANT;
        String content = "Response";

        message.setId(id);
        message.setConversation(conversation);
        message.setRole(role);
        message.setContent(content);

        assertEquals(id, message.getId());
        assertEquals(conversation, message.getConversation());
        assertEquals(role, message.getRole());
        assertEquals(content, message.getContent());
    }
}