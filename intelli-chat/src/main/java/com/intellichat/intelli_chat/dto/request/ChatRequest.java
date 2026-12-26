package com.intellichat.intelli_chat.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Chat request containing user message")
public class ChatRequest {

    @Schema(description = "User message to send to AI", example = "Explain Java Stream API with an example", required = true)
    @NotBlank(message = "Message must not be blank")
    private String message;

    public ChatRequest() {}

    public ChatRequest(String message) {
        this.message = message;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatRequest that = (ChatRequest) o;
        return message != null ? message.equals(that.message) : that.message == null;
    }

    @Override
    public int hashCode() { return message != null ? message.hashCode() : 0; }

    @Override
    public String toString() {
        return "ChatRequest(message=" + message + ")";
    }
}