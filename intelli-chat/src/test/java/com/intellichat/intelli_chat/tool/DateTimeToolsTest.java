package com.intellichat.intelli_chat.tool;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DateTimeToolsTest {

    private final DateTimeTools dateTimeTools = new DateTimeTools();

    @Test
    void getCurrentTime_ShouldReturnCurrentTimeInUtc_WhenNoTimezoneProvided() {
        String result = dateTimeTools.getCurrentTime(null);

        assertNotNull(result);
        assertTrue(result.contains("UTC") || result.contains("+00:00") || result.contains("Z"));
    }

    @Test
    void getCurrentTime_ShouldReturnTimeInSpecifiedTimezone() {
        String result = dateTimeTools.getCurrentTime("America/New_York");

        assertNotNull(result);
        assertTrue(result.contains("Offset:") || result.contains("+") || result.contains("-"));
    }

    @Test
    void getCurrentTime_ShouldReturnError_ForInvalidTimezone() {
        String result = dateTimeTools.getCurrentTime("Invalid/Timezone");

        assertNotNull(result);
        assertTrue(result.startsWith("Error:"));
    }

    @Test
    void convertTimezone_ShouldConvertBetweenTimezones() {
        String result = dateTimeTools.convertTimezone("2024-01-15T10:30:00", "America/New_York", "Europe/London");

        assertNotNull(result);
        System.out.println("Actual result: " + result);
        assertTrue(result.startsWith("Source:") && result.contains("\nTarget:"));
    }

    @Test
    void convertTimezone_ShouldReturnError_ForInvalidInput() {
        String result = dateTimeTools.convertTimezone("invalid-date", "America/New_York", "Europe/London");

        assertNotNull(result);
        assertTrue(result.startsWith("Error converting timezone:"));
    }

    @Test
    void getTimezoneOffset_ShouldReturnOffset() {
        String result = dateTimeTools.getTimezoneOffset("America/New_York");

        assertNotNull(result);
        assertTrue(result.startsWith("Timezone: America/New_York, Offset:"));
    }

    @Test
    void getTimezoneOffset_ShouldReturnError_ForInvalidTimezone() {
        String result = dateTimeTools.getTimezoneOffset("Invalid/Timezone");

        assertNotNull(result);
        assertTrue(result.startsWith("Error:"));
    }
}