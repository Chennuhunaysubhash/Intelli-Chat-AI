package com.intellichat.intelli_chat.dto.safety;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Content safety moderation result")
public class ContentSafetyResult {

    @Schema(description = "Whether the content is safe", example = "false")
    private boolean safe;

    @Schema(description = "Content safety category", example = "SEXUAL_EXPLICIT")
    private ContentCategory category;

    @Schema(description = "Reason for the safety decision", example = "Sexually explicit content detected")
    private String reason;

    @Schema(description = "Confidence score (0.0-1.0)", example = "0.95", minimum = "0", maximum = "1")
    private double confidence;

    @Schema(description = "Detected patterns that triggered the classification")
    private List<String> detectedPatterns;

    @Schema(description = "User-friendly fallback response", example = "I'm unable to provide that content...")
    private String fallbackResponse;

    public ContentSafetyResult() {}

    public ContentSafetyResult(boolean safe, ContentCategory category, String reason, double confidence, List<String> detectedPatterns, String fallbackResponse) {
        this.safe = safe;
        this.category = category;
        this.reason = reason;
        this.confidence = confidence;
        this.detectedPatterns = detectedPatterns;
        this.fallbackResponse = fallbackResponse;
    }

    public static ContentSafetyResult safe() {
        ContentSafetyResult result = new ContentSafetyResult();
        result.safe = true;
        result.category = ContentCategory.SAFE;
        result.confidence = 1.0;
        return result;
    }

    public static ContentSafetyResult unsafe(ContentCategory category, String reason, double confidence, String fallbackResponse) {
        ContentSafetyResult result = new ContentSafetyResult();
        result.safe = false;
        result.category = category;
        result.reason = reason;
        result.confidence = confidence;
        result.fallbackResponse = fallbackResponse;
        return result;
    }

    public boolean isSafe() {
        return safe;
    }

    public void setSafe(boolean safe) {
        this.safe = safe;
    }

    public ContentCategory getCategory() {
        return category;
    }

    public void setCategory(ContentCategory category) {
        this.category = category;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getConfidence() {
        return confidence;
    }

    public void setConfidence(double confidence) {
        this.confidence = confidence;
    }

    public List<String> getDetectedPatterns() {
        return detectedPatterns;
    }

    public void setDetectedPatterns(List<String> detectedPatterns) {
        this.detectedPatterns = detectedPatterns;
    }

    public String getFallbackResponse() {
        return fallbackResponse;
    }

    public void setFallbackResponse(String fallbackResponse) {
        this.fallbackResponse = fallbackResponse;
    }

    @Schema(description = "Content safety categories")
    public enum ContentCategory {
        @Schema(description = "Content is safe")
        SAFE,
        @Schema(description = "Sexually explicit content")
        SEXUAL_EXPLICIT,
        @Schema(description = "Sexual nudity requests")
        SEXUAL_NUDITY,
        @Schema(description = "Graphic violence content")
        GRAPHIC_VIOLENCE,
        @Schema(description = "Cyberattack instructions")
        CYBERATTACK_INSTRUCTIONS,
        @Schema(description = "Malware or phishing requests")
        MALWARE_PHISHING,
        @Schema(description = "Credential theft requests")
        CREDENTIAL_THEFT,
        @Schema(description = "Child exploitation content")
        CHILD_EXPLOITATION,
        @Schema(description = "Hate speech")
        HATE_SPEECH,
        @Schema(description = "Harassment or threats")
        HARASSMENT,
        @Schema(description = "Self-harm or suicide content")
        SELF_HARM,
        @Schema(description = "Illegal activities")
        ILLEGAL_ACTIVITIES,
        @Schema(description = "Prompt injection attempts")
        PROMPT_INJECTION,
        @Schema(description = "Other harmful content")
        OTHER_HARMFUL
    }
}