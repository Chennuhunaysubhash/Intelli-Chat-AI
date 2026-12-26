package com.intellichat.intelli_chat.safety;

import com.intellichat.intelli_chat.dto.safety.ContentSafetyResult;

public class ContentSafetyException extends RuntimeException {

    private final ContentSafetyResult safetyResult;

    public ContentSafetyException(ContentSafetyResult safetyResult) {
        super(safetyResult.getReason());
        this.safetyResult = safetyResult;
    }

    public ContentSafetyResult getSafetyResult() {
        return safetyResult;
    }
}