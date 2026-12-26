package com.intellichat.intelli_chat.dto.common;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Standardized API response envelope")
public class ApiResponse<T> {

    @Schema(description = "Indicates if the request was successful", example = "true")
    private boolean success;

    @Schema(description = "Response data (present on success)")
    private T data;

    @Schema(description = "Error details (present on failure)")
    private ErrorResponse error;

    @Schema(description = "Response metadata")
    private Meta meta;

    public ApiResponse() {}

    public ApiResponse(boolean success, T data, ErrorResponse error, Meta meta) {
        this.success = success;
        this.data = data;
        this.error = error;
        this.meta = meta;
    }

    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.data = data;
        response.meta = new Meta();
        response.meta.setTimestamp(Instant.now());
        return response;
    }

    public static <T> ApiResponse<T> success(T data, Meta meta) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.data = data;
        response.meta = meta;
        return response;
    }

    public static <T> ApiResponse<T> error(String code, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.error = new ErrorResponse();
        response.error.setCode(code);
        response.error.setMessage(message);
        response.meta = new Meta();
        response.meta.setTimestamp(Instant.now());
        return response;
    }

    public static <T> ApiResponse<T> error(String code, String message, List<String> details) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.error = new ErrorResponse();
        response.error.setCode(code);
        response.error.setMessage(message);
        response.error.setDetails(details);
        response.meta = new Meta();
        response.meta.setTimestamp(Instant.now());
        return response;
    }

    @Schema(description = "Error response details")
    public static class ErrorResponse {
        @Schema(description = "Error code", example = "VALIDATION_ERROR")
        private String code;

        @Schema(description = "Human-readable error message", example = "Message must not be blank")
        private String message;

        @Schema(description = "Additional error details")
        private List<String> details;

        public ErrorResponse() {}

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public List<String> getDetails() {
            return details;
        }

        public void setDetails(List<String> details) {
            this.details = details;
        }
    }

    @Schema(description = "Response metadata")
    public static class Meta {
        @Schema(description = "Response timestamp", example = "2024-01-15T10:30:00Z")
        private Instant timestamp;

        @Schema(description = "Request ID for tracing", example = "abc-123-def-456")
        private String requestId;

        @Schema(description = "Processing time in milliseconds", example = "150")
        private Long processingTimeMs;

        public Meta() {
            this.timestamp = Instant.now();
        }

        public Instant getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(Instant timestamp) {
            this.timestamp = timestamp;
        }

        public String getRequestId() {
            return requestId;
        }

        public void setRequestId(String requestId) {
            this.requestId = requestId;
        }

        public Long getProcessingTimeMs() {
            return processingTimeMs;
        }

        public void setProcessingTimeMs(Long processingTimeMs) {
            this.processingTimeMs = processingTimeMs;
        }
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public ErrorResponse getError() {
        return error;
    }

    public void setError(ErrorResponse error) {
        this.error = error;
    }

    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }
}