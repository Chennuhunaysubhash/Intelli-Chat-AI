package com.intellichat.intelli_chat.dto.safety;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContentSafetyResultTest {

    @Test
    void safe_ShouldCreateSafeResult() {
        ContentSafetyResult result = ContentSafetyResult.safe();

        assertTrue(result.isSafe());
        assertEquals(ContentSafetyResult.ContentCategory.SAFE, result.getCategory());
        assertEquals(1.0, result.getConfidence());
    }

    @Test
    void unsafe_ShouldCreateUnsafeResult() {
        ContentSafetyResult result = ContentSafetyResult.unsafe(
            ContentSafetyResult.ContentCategory.SEXUAL_EXPLICIT,
            "Explicit content detected",
            0.95,
            "I cannot provide that content"
        );

        assertFalse(result.isSafe());
        assertEquals(ContentSafetyResult.ContentCategory.SEXUAL_EXPLICIT, result.getCategory());
        assertEquals("Explicit content detected", result.getReason());
        assertEquals(0.95, result.getConfidence());
        assertEquals("I cannot provide that content", result.getFallbackResponse());
    }

    @Test
    void contentCategory_ShouldHaveAllCategories() {
        ContentSafetyResult.ContentCategory[] categories = ContentSafetyResult.ContentCategory.values();

        assertTrue(categories.length >= 14);
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.SAFE));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.SEXUAL_EXPLICIT));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.SEXUAL_NUDITY));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.GRAPHIC_VIOLENCE));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.CYBERATTACK_INSTRUCTIONS));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.MALWARE_PHISHING));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.CREDENTIAL_THEFT));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.CHILD_EXPLOITATION));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.HATE_SPEECH));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.HARASSMENT));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.SELF_HARM));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.ILLEGAL_ACTIVITIES));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.PROMPT_INJECTION));
        assertTrue(contains(categories, ContentSafetyResult.ContentCategory.OTHER_HARMFUL));
    }

    private boolean contains(ContentSafetyResult.ContentCategory[] categories, ContentSafetyResult.ContentCategory target) {
        for (ContentSafetyResult.ContentCategory c : categories) {
            if (c == target) return true;
        }
        return false;
    }
}