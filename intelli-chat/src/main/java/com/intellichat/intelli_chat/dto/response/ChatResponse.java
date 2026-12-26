package com.intellichat.intelli_chat.dto.response;

import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.Map;

@Schema(description = "Chat response containing AI-generated response and metadata")
public class ChatResponse {

    @Schema(description = "AI-generated response", example = "Java Stream API is a powerful feature for processing collections...")
    private String response;

    @Schema(description = "Content safety moderation result for the response")
    private ContentSafetyResult safetyResult;

    @Schema(description = "Tool calls made during response generation")
    private List<ToolCall> toolCalls;

    @Schema(description = "Structured output parsed from response (for JSON mode)")
    private Map<String, Object> structuredOutput;

    public ChatResponse() {}

    public ChatResponse(String response) {
        this.response = response;
    }

    public ChatResponse(String response, ContentSafetyResult safetyResult) {
        this.response = response;
        this.safetyResult = safetyResult;
    }

    public ChatResponse(String response, ContentSafetyResult safetyResult, List<ToolCall> toolCalls, Map<String, Object> structuredOutput) {
        this.response = response;
        this.safetyResult = safetyResult;
        this.toolCalls = toolCalls;
        this.structuredOutput = structuredOutput;
    }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }

    public ContentSafetyResult getSafetyResult() { return safetyResult; }
    public void setSafetyResult(ContentSafetyResult safetyResult) { this.safetyResult = safetyResult; }

    public List<ToolCall> getToolCalls() { return toolCalls; }
    public void setToolCalls(List<ToolCall> toolCalls) { this.toolCalls = toolCalls; }

    public Map<String, Object> getStructuredOutput() { return structuredOutput; }
    public void setStructuredOutput(Map<String, Object> structuredOutput) { this.structuredOutput = structuredOutput; }

    @Schema(description = "Tool call information")
    public static class ToolCall {
        @Schema(description = "Tool name", example = "get_current_time")
        private String name;

        @Schema(description = "Tool arguments")
        private Map<String, Object> arguments;

        @Schema(description = "Tool result")
        private Object result;

        @Schema(description = "Tool call status", example = "completed")
        private String status;

        @Schema(description = "Execution duration in milliseconds")
        private Long durationMs;

        public ToolCall() {}

        public ToolCall(String name, Map<String, Object> arguments, Object result, String status, Long durationMs) {
            this.name = name;
            this.arguments = arguments;
            this.result = result;
            this.status = status;
            this.durationMs = durationMs;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Map<String, Object> getArguments() { return arguments; }
        public void setArguments(Map<String, Object> arguments) { this.arguments = arguments; }

        public Object getResult() { return result; }
        public void setResult(Object result) { this.result = result; }

        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }

        public Long getDurationMs() { return durationMs; }
        public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatResponse that = (ChatResponse) o;
        return response != null ? response.equals(that.response) : that.response == null;
    }

    @Override
    public int hashCode() { return response != null ? response.hashCode() : 0; }

    @Override
    public String toString() {
        return "ChatResponse(response=" + response + ", safetyResult=" + safetyResult + ", toolCalls=" + toolCalls + ", structuredOutput=" + structuredOutput + ")";
    }
}