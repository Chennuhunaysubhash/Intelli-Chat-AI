package com.intellichat.intelli_chat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intellichat.intelli_chat.dto.common.PageResponse;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.service.ConversationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ConversationControllerTest {

    @Mock
    private ConversationService conversationService;

    @InjectMocks
    private ConversationController conversationController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void createConversation_ShouldReturnConversation() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        UUID id = UUID.randomUUID();
        Conversation conversation = new Conversation("Test Conversation");
        conversation.setId(id);

        when(conversationService.createConversation(anyString())).thenReturn(conversation);

        ConversationController.CreateConversationRequest request = new ConversationController.CreateConversationRequest();
        request.setTitle("Test Conversation");

        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Test Conversation"))
                .andExpect(jsonPath("$.data.id").value(id.toString()));
    }

    @Test
    void createConversation_ShouldReturnBadRequest_WhenTitleIsBlank() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        ConversationController.CreateConversationRequest request = new ConversationController.CreateConversationRequest();
        request.setTitle("");

        mockMvc.perform(post("/api/conversations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllConversations_ShouldReturnList() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        List<Conversation> conversations = List.of(
                new Conversation("Conv 1"),
                new Conversation("Conv 2")
        );

        Page<Conversation> page = new PageImpl<>(conversations);
        doReturn(page).when(conversationService).getConversations(anyInt(), anyInt(), isNull(), anyString());

        mockMvc.perform(get("/api/conversations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(2));
    }

    @Test
    void getConversation_ShouldReturnConversation() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        UUID id = UUID.randomUUID();
        Conversation conversation = new Conversation("Test");
        conversation.setId(id);

        when(conversationService.getConversationById(id)).thenReturn(conversation);

        mockMvc.perform(get("/api/conversations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(id.toString()))
                .andExpect(jsonPath("$.data.title").value("Test"));
    }

    @Test
    void getConversationMessages_ShouldReturnMessages() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        UUID id = UUID.randomUUID();
        List<ChatMessage> messages = List.of(
                new ChatMessage(new Conversation(), ChatMessage.MessageRole.USER, "Hello"),
                new ChatMessage(new Conversation(), ChatMessage.MessageRole.ASSISTANT, "Hi!")
        );

        when(conversationService.getConversationHistory(id)).thenReturn(messages);

        mockMvc.perform(get("/api/conversations/{id}/messages", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void deleteConversation_ShouldReturnSuccess() throws Exception {
        mockMvc = MockMvcBuilders.standaloneSetup(conversationController).build();

        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/conversations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}