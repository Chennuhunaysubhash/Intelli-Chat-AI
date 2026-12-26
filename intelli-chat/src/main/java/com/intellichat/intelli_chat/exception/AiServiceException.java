package com.intellichat.intelli_chat.exception;

public class AiServiceException extends RuntimeException {

    private final String provider;
    private final String errorCode;

    public AiServiceException(String message, String provider, String errorCode) {
        super(message);
        this.provider = provider;
        this.errorCode = errorCode;
    }

    public AiServiceException(String message, String provider, String errorCode, Throwable cause) {
        super(message, cause);
        this.provider = provider;
        this.errorCode = errorCode;
    }

    public String getProvider() {
        return provider;
    }

    public String getErrorCode() {
        return errorCode;
    }
}