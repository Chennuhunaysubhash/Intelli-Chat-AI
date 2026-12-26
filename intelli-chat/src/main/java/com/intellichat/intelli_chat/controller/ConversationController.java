package com.intellichat.intelli_chat.controller;

import com.intellichat.intelli_chat.dto.common.ApiResponse;
import com.intellichat.intelli_chat.dto.common.PageResponse;
import com.intellichat.intelli_chat.entity.ChatMessage;
import com.intellichat.intelli_chat.entity.Conversation;
import com.intellichat.intelli_chat.service.ConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
@Tag(name = "Conversations", description = "Conversation management endpoints (CRUD, history, search, pinning)")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @Operation(
            summary = "Create a new conversation",
            description = "Creates a new conversation with the given title. Returns the created conversation with its UUID."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation created successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - title is blank",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping
    public ResponseEntity<ApiResponse<Conversation>> createConversation(
            @Parameter(description = "Create conversation request with title", required = true)
            @Valid @RequestBody CreateConversationRequest request) {
        Conversation conversation = conversationService.createConversation(request.getTitle());
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    @Operation(
            summary = "List conversations with pagination and search",
            description = "Returns a paginated list of conversations, optionally filtered by title search. Supports sorting by title, createdAt, or updatedAt."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Paginated list of conversations",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid pagination parameters",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<Conversation>>> getAllConversations(
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size (max 100)", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Search term for conversation title (case-insensitive)")
            @RequestParam(required = false) String search,
            @Parameter(description = "Sort field and direction (e.g., 'updatedAt,desc', 'title,asc')", example = "updatedAt,desc")
            @RequestParam(defaultValue = "updatedAt,desc") String sort) {

        var pageResult = conversationService.getConversations(page, size, search, sort);
        PageResponse<Conversation> response = PageResponse.from(pageResult);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @Operation(
            summary = "Get a conversation by ID",
            description = "Retrieves a conversation with all its messages by UUID."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Conversation>> getConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(conversationService.getConversationById(id)));
    }

    @Operation(
            summary = "Get conversation message history",
            description = "Retrieves all messages in a conversation, ordered by creation time."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "List of messages",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @GetMapping("/{id}/messages")
    public ResponseEntity<ApiResponse<List<ChatMessage>>> getConversationMessages(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.success(conversationService.getConversationHistory(id)));
    }

    @Operation(
            summary = "Update conversation title",
            description = "Renames a conversation with the given title."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation renamed successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request - title is blank or too long",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Conversation>> updateConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Update conversation request with new title", required = true)
            @Valid @RequestBody UpdateConversationRequest request) {
        Conversation conversation = conversationService.updateTitle(id, request.getTitle());
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    @Operation(
            summary = "Pin a conversation",
            description = "Pins a conversation to the top of the list. Sets pinned=true and pinnedAt to current timestamp."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation pinned successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @PostMapping("/{id}/pin")
    public ResponseEntity<ApiResponse<Conversation>> pinConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id) {
        Conversation conversation = conversationService.pinConversation(id);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    @Operation(
            summary = "Unpin a conversation",
            description = "Unpins a conversation. Sets pinned=false and pinnedAt to null."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation unpinned successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @DeleteMapping("/{id}/pin")
    public ResponseEntity<ApiResponse<Conversation>> unpinConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id) {
        Conversation conversation = conversationService.unpinConversation(id);
        return ResponseEntity.ok(ApiResponse.success(conversation));
    }

    @Operation(
            summary = "Delete a conversation",
            description = "Deletes a conversation and all its messages by UUID."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Conversation deleted successfully",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Conversation not found",
                    content = @Content(schema = @Schema(implementation = ApiResponse.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteConversation(
            @Parameter(description = "Conversation UUID", required = true)
            @PathVariable UUID id) {
        conversationService.deleteConversation(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @Schema(description = "Request to create a new conversation")
    public static class CreateConversationRequest {
        @Schema(description = "Conversation title", example = "Java Stream API Discussion", required = true)
        @NotBlank(message = "Title must not be blank")
        private String title;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }

    @Schema(description = "Request to update a conversation")
    public static class UpdateConversationRequest {
        @Schema(description = "Conversation title", example = "Updated Title", required = true)
        @NotBlank(message = "Title must not be blank")
        @Size(max = 100, message = "Title must not exceed 100 characters")
        private String title;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}