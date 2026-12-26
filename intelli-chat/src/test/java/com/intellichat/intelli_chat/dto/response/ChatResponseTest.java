package com.intellichat.intelli_chat.dto.response;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChatResponseTest {

    @Test
    void testConstructorAndGetter() {
        String response = "AI response";
        ChatResponse chatResponse = new ChatResponse(response);

        assertEquals(response, chatResponse.getResponse());
    }

    @Test
    void testSetterAndGetter() {
        ChatResponse chatResponse = new ChatResponse(null);
        String response = "AI response";

        chatResponse.setResponse(response);

        assertEquals(response, chatResponse.getResponse());
    }

    @Test
    void testDefaultValues() {
        ChatResponse chatResponse = new ChatResponse(null);

        assertNull(chatResponse.getResponse());
    }

    @Test
    void testEqualsAndHashCode() {
        ChatResponse response1 = new ChatResponse("Test response");
        ChatResponse response2 = new ChatResponse("Test response");
        ChatResponse response3 = new ChatResponse("Different response");

        assertEquals(response1, response2);
        assertEquals(response1.hashCode(), response2.hashCode());
        assertEquals(false, response1.equals(response3));
    }

    @Test
    void testToString() {
        ChatResponse response = new ChatResponse("Test response");

        String toString = response.toString();

        assertEquals("ChatResponse(response=Test response, safetyResult=null, toolCalls=null, structuredOutput=null)", toString);
    }
}