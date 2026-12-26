package com.intellichat.intelli_chat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellichat.intelli_chat.dto.request.ChatRequest;
import com.intellichat.intelli_chat.dto.response.ChatResponse;
import com.intellichat.intelli_chat.service.ChatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    @InjectMocks
    private ChatController chatController;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void chat_ShouldReturnResponse_WhenValidRequest() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();

        String userMessage = "Explain Java Stream API";
        String aiResponse = "Java Stream API is a powerful feature...";

        when(chatService.chat(anyString())).thenReturn(new ChatResponse(aiResponse));

        ChatRequest request = new ChatRequest();
        request.setMessage(userMessage);

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.response").value(aiResponse));
    }

    @Test
    void chat_ShouldReturnBadRequest_WhenMessageIsBlank() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();

        ChatRequest request = new ChatRequest();
        request.setMessage("");

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void chat_ShouldReturnBadRequest_WhenMessageIsNull() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();

        ChatRequest request = new ChatRequest();
        request.setMessage(null);

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void chat_ShouldReturnBadRequest_WhenMessageIsMissing() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(chatController).build();

        String json = "{}";

        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}