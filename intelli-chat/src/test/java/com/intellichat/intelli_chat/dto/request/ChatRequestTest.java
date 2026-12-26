package com.intellichat.intelli_chat.dto.request;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChatRequestTest {

    @Test
    void testGettersAndSetters() {
        ChatRequest request = new ChatRequest();
        String message = "Test message";

        request.setMessage(message);

        assertEquals(message, request.getMessage());
    }

    @Test
    void testDefaultConstructor() {
        ChatRequest request = new ChatRequest();

        assertNull(request.getMessage());
    }

    @Test
    void testEqualsAndHashCode() {
        ChatRequest request1 = new ChatRequest();
        request1.setMessage("Test message");

        ChatRequest request2 = new ChatRequest();
        request2.setMessage("Test message");

        ChatRequest request3 = new ChatRequest();
        request3.setMessage("Different message");

        assertEquals(request1, request2);
        assertEquals(request1.hashCode(), request2.hashCode());
        assertEquals(false, request1.equals(request3));
    }

    @Test
    void testToString() {
        ChatRequest request = new ChatRequest();
        request.setMessage("Test message");

        String toString = request.toString();

        assertEquals("ChatRequest(message=Test message)", toString);
    }
}