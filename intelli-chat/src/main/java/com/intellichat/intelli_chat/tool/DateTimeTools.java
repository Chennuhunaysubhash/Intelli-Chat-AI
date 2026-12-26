package com.intellichat.intelli_chat.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Component
public class DateTimeTools {

    @Tool(name = "get_current_time", description = "Get the current date and time in a specified timezone")
    public String getCurrentTime(
            @ToolParam(description = "IANA timezone ID (e.g., 'America/New_York', 'Europe/London', 'Asia/Tokyo'). Defaults to UTC.") String timezone) {
        
        ZoneId zoneId;
        try {
            zoneId = timezone != null && !timezone.isBlank() ? ZoneId.of(timezone) : ZoneId.of("UTC");
        } catch (Exception e) {
            return "Error: Invalid timezone '" + timezone + "'. Using UTC. Error: " + e.getMessage();
        }

        ZonedDateTime now = ZonedDateTime.now(zoneId);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z (XXX)");
        return now.format(formatter);
    }

    @Tool(name = "convert_timezone", description = "Convert a date/time from one timezone to another")
    public String convertTimezone(
            @ToolParam(description = "Source date/time in ISO format (e.g., '2024-01-15T10:30:00' or '2024-01-15T10:30:00Z')") String sourceDateTime,
            @ToolParam(description = "Source timezone (IANA ID, e.g., 'America/New_York')") String sourceTimezone,
            @ToolParam(description = "Target timezone (IANA ID, e.g., 'Europe/London')") String targetTimezone) {
        
        try {
            ZoneId sourceZone = ZoneId.of(sourceTimezone);
            ZoneId targetZone = ZoneId.of(targetTimezone);
            
            LocalDateTime localDateTime;
            try {
                ZonedDateTime parsed = ZonedDateTime.parse(sourceDateTime);
                localDateTime = parsed.toLocalDateTime();
            } catch (DateTimeParseException e) {
                localDateTime = LocalDateTime.parse(sourceDateTime);
            }
            
            ZonedDateTime sourceZdt = localDateTime.atZone(sourceZone);
            ZonedDateTime targetZdt = sourceZdt.withZoneSameInstant(targetZone);
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z (XXX)");
            return "Source: " + sourceZdt.format(formatter) + 
                   "\nTarget: " + targetZdt.format(formatter);
        } catch (Exception e) {
            return "Error converting timezone: " + e.getMessage();
        }
    }

    @Tool(name = "get_timezone_offset", description = "Get the UTC offset for a timezone at current time")
    public String getTimezoneOffset(
            @ToolParam(description = "IANA timezone ID (e.g., 'America/New_York', 'Europe/London')") String timezone) {
        
        try {
            ZoneId zoneId = ZoneId.of(timezone);
            ZonedDateTime now = ZonedDateTime.now(zoneId);
            return "Timezone: " + timezone + ", Offset: " + now.getOffset().getId();
        } catch (Exception e) {
            return "Error: Invalid timezone '" + timezone + "'. Error: " + e.getMessage();
        }
    }
}