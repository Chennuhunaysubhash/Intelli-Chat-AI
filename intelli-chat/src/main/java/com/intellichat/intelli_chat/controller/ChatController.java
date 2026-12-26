package com.intellichat.intelli_chat.controller;

import com.intellichat.intelli_chat.dto.common.ApiResponse;
import com.intellichat.intelli_chat.dto.request.ChatRequest;
import com.intellichat.intelli_chat.dto.response.ChatResponse;
import com.intellichat.intelli_chat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "AI chat endpoints (basic, streaming, conversation)")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @Operation(
            summary = "Send a message and receive AI response",
            description = "Sends a message to the AI model and returns a complete response. " +
                    "Content safety moderation is applied to both input and output. " +
                    "Returns response with content safety metadata."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response with metadata",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - message is blank",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "AI service unavailable",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @Parameter(description = "Chat request with user message", required = true)
            @Valid @RequestBody ChatRequest request) {
        ChatResponse response = chatService.chat(request.getMessage());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Send a message within a conversation context",
            description = "Sends a message to the AI model with conversation history for context. " +
                    "The conversation history is loaded and included in the prompt for contextual responses. " +
                    "Returns response with content safety metadata."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Successful response with metadata",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - message is blank",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "502", description = "AI service unavailable",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/conversation/{conversationId}")
    public ResponseEntity<ApiResponse<ChatResponse>> chatWithConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID conversationId,
            @Parameter(description = "Chat request with user message", required = true)
            @Valid @RequestBody ChatRequest request) {
        ChatResponse response = chatService.chatWithConversation(conversationId, request.getMessage());
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Stream AI response via Server-Sent Events (GET)",
            description = "Streams the AI response chunk by chunk using Server-Sent Events (SSE). " +
                    "Each chunk is sent as a separate SSE event. Content safety moderation is applied to input."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "SSE stream of response chunks"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - message parameter missing")
    })
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStream(
            @Parameter(description = "User message to send to AI", required = true)
            @RequestParam String message) {
        return chatService.chatStream(message)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .event("chunk")
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .data("[DONE]")
                        .event("done")
                        .build()));
    }

    @Operation(
            summary = "Stream AI response with conversation context via SSE (GET)",
            description = "Streams the AI response with conversation history context using Server-Sent Events (SSE). " +
                    "Conversation history is loaded and included for contextual responses."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "SSE stream of response chunks"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - missing parameters"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found")
    })
    @GetMapping(value = "/conversation/{conversationId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatWithConversationStream(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID conversationId,
            @Parameter(description = "User message to send to AI", required = true)
            @RequestParam String message) {
        return chatService.chatWithConversationStream(conversationId, message)
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .event("chunk")
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .data("[DONE]")
                        .event("done")
                        .build()));
    }

    @Operation(
            summary = "Stream AI response via Server-Sent Events (POST)",
            description = "Streams the AI response chunk by chunk using Server-Sent Events (SSE) via POST. " +
                    "Accepts JSON request body. Content safety moderation is applied to input."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "SSE stream of response chunks"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - message is blank")
    })
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatStreamPost(
            @Parameter(description = "Chat request with user message", required = true)
            @Valid @RequestBody ChatRequest request) {
        return chatService.chatStream(request.getMessage())
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .event("chunk")
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .data("[DONE]")
                        .event("done")
                        .build()));
    }

    @Operation(
            summary = "Stream AI response with conversation context via SSE (POST)",
            description = "Streams the AI response with conversation history context using Server-Sent Events (SSE) via POST. " +
                    "Accepts JSON request body. Conversation history is loaded for contextual responses."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "SSE stream of response chunks"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - message is blank"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found")
    })
    @PostMapping(value = "/conversation/{conversationId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> chatWithConversationStreamPost(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID conversationId,
            @Parameter(description = "Chat request with user message", required = true)
            @Valid @RequestBody ChatRequest request) {
        return chatService.chatWithConversationStream(conversationId, request.getMessage())
                .map(chunk -> ServerSentEvent.<String>builder()
                        .data(chunk)
                        .event("chunk")
                        .build())
                .concatWith(Flux.just(ServerSentEvent.<String>builder()
                        .data("[DONE]")
                        .event("done")
                        .build()));
    }

    @Operation(
            summary = "Stop active stream for a conversation",
            description = "Cancels the currently running LLM stream for this conversation. " +
                    "Returns immediately - if no active stream exists, returns success (idempotent)."
    )
    @io.swagger.v3.oas.annotations.responses.ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stream stopped or no active stream",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @io.swagger.v3.oas.annotations.media.Content(schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/conversation/{conversationId}/stop")
    public ResponseEntity<ApiResponse<Void>> stopStream(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID conversationId) {
        chatService.cancelStream(conversationId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
}