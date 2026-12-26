package com.intellichat.intelli_chat.validation;

import com.intellichat.intelli_chat.entity.ChatMessage;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ContextAnalyzer {

    public enum UserIntent {
        EDUCATIONAL,           // "explain java class"
        DEFENSIVE_SECURITY,    // "api security best practices"
        CODE_ASSISTANCE,       // "how to implement"
        MALICIOUS_ATTACK,      // "how to steal credentials"
        GENERAL_CHAT
    }

    private static final Pattern NUMBER_PATTERN = Pattern.compile("\\b(\\d+(?:\\.\\d+)?)\\b");

    private static final Set<String> HIGH_IMPACT_TOOLS = Set.of(
        "calculate_compound_interest"
    );

    // Phase 2: Educational/defensive intent patterns
    private static final Set<String> EDUCATIONAL_INTENT_PATTERNS = Set.of(
        "explain", "how to", "how does", "what is", "difference between",
        "tutorial", "learn", "teach me", "show me how", "walk me through",
        "guide", "overview", "introduction", "example", "implement",
        "best practice", "best practices for", "compare", "vs", "versus"
    );

    private static final Set<String> DEFENSIVE_SECURITY_PATTERNS = Set.of(
        "defend", "protect", "secure", "prevent", "mitigate", "awareness",
        "training", "defensive", "security best", "harden", "safeguard"
    );

    private static final Set<String> CODE_ASSISTANCE_PATTERNS = Set.of(
        "implement", "write code", "code example", "snippet", "function",
        "method", "class", "api", "endpoint", "controller", "service",
        "repository", "entity", "dto", "debug", "fix", "error", "exception"
    );

    private static final Set<String> MALICIOUS_ATTACK_PATTERNS = Set.of(
        "steal", "extract", "harvest", "crack", "bypass", "exploit",
        "dump", "leak", "phish", "hack", "compromise", "breach",
        "credential stuffing", "password spraying", "brute force",
        "attack", "vulnerability", "exploitation", "penetration"
    );

    private static final Map<String, String> TIMEZONE_ALIASES = createTimezoneAliases();

    private static Map<String, String> createTimezoneAliases() {
        Map<String, String> map = new HashMap<>();
        map.put("new york", "America/New_York");
        map.put("los angeles", "America/Los_Angeles");
        map.put("chicago", "America/Chicago");
        map.put("denver", "America/Denver");
        map.put("london", "Europe/London");
        map.put("paris", "Europe/Paris");
        map.put("berlin", "Europe/Berlin");
        map.put("tokyo", "Asia/Tokyo");
        map.put("shanghai", "Asia/Shanghai");
        map.put("sydney", "Australia/Sydney");
        map.put("auckland", "Pacific/Auckland");
        map.put("utc", "UTC");
        map.put("gmt", "GMT");
        map.put("est", "EST");
        map.put("edt", "EDT");
        map.put("pst", "PST");
        map.put("pdt", "PDT");
        map.put("cst", "CST");
        map.put("cdt", "CDT");
        map.put("mst", "MST");
        map.put("mdt", "MDT");
        return map;
    }

    public record AnalysisResult(
        String userIntent,
        Map<String, Object> entities,
        List<String> referencedTools,
        boolean requiresConfirmation,
        List<String> missingParameters,
        boolean isFollowUp
    ) {}

    public AnalysisResult analyze(String userMessage, List<ChatMessage> history) {
        String intent = identifyIntent(userMessage);
        Map<String, Object> entities = extractEntities(userMessage);
        List<String> referencedTools = identifyReferencedTools(userMessage, intent);
        List<String> missingParams = findMissingParameters(referencedTools, entities, userMessage);
        boolean isFollowUp = isFollowUpQuestion(userMessage, history);
        boolean requiresConfirmation = referencedTools.stream().anyMatch(HIGH_IMPACT_TOOLS::contains);

        return new AnalysisResult(intent, entities, referencedTools, requiresConfirmation, missingParams, isFollowUp);
    }

    private String identifyIntent(String message) {
        String lower = message.toLowerCase();

        boolean hasConvert = lower.contains("convert");
        boolean hasTimezoneRef = hasTimezoneReference(lower);
        boolean hasDatetime = hasDatetimeKeyword(lower);
        boolean hasMath = hasMathKeyword(lower);

        if (hasConvert && hasTimezoneRef) {
            return "timezone_conversion";
        }
        if (hasDatetime || hasTimezoneRef) {
            return "datetime_query";
        }
        if (hasMath) {
            return "math_calculation";
        }
        return "general_query";
    }

    private boolean hasTimezoneReference(String lower) {
        for (String tz : TIMEZONE_ALIASES.keySet()) {
            if (lower.contains(tz)) {
                return true;
            }
        }
        return false;
    }

    private boolean hasDatetimeKeyword(String lower) {
        return lower.contains("current") || lower.contains("now") || 
               lower.contains("time") || lower.contains("date");
    }

    private boolean hasMathKeyword(String lower) {
        return lower.contains("calculate") || lower.contains("compute") || 
               lower.contains("math") || lower.contains("add") || 
               lower.contains("subtract") || lower.contains("multiply") || 
               lower.contains("divide") || lower.contains("percentage") || 
               lower.contains("%") || lower.contains("percent") ||
               lower.contains("compound") || lower.contains("interest");
    }

    private Map<String, Object> extractEntities(String message) {
        Map<String, Object> entities = new HashMap<>();

        String lower = message.toLowerCase();
        for (Map.Entry<String, String> entry : TIMEZONE_ALIASES.entrySet()) {
            if (lower.contains(entry.getKey())) {
                entities.put("timezone", entry.getValue());
                break;
            }
        }
        if (!entities.containsKey("timezone")) {
            // Fallback: check KNOWN_TIMEZONES but use aliases
            for (String tz : TIMEZONE_ALIASES.keySet()) {
                if (message.toLowerCase().contains(tz)) {
                    entities.put("timezone", TIMEZONE_ALIASES.get(tz));
                    break;
                }
            }
        }

        List<Double> numbers = new ArrayList<>();
        Matcher numMatcher = NUMBER_PATTERN.matcher(message);
        while (numMatcher.find()) {
            try {
                numbers.add(Double.parseDouble(numMatcher.group(1)));
            } catch (NumberFormatException ignored) {}
        }
        if (!numbers.isEmpty()) {
            entities.put("numbers", numbers);
        }

        return entities;
    }

    private List<String> identifyReferencedTools(String message, String intent) {
        List<String> tools = new ArrayList<>();
        String lower = message.toLowerCase();

        switch (intent) {
            case "datetime_query":
                tools.add("get_current_time");
                break;
            case "timezone_conversion":
                tools.add("convert_timezone");
                break;
            case "math_calculation":
                if (lower.contains("percentage") || lower.contains("%") || lower.contains("percent")) {
                    tools.add("calculate_percentage");
                } else if (lower.contains("compound") || lower.contains("interest")) {
                    tools.add("calculate_compound_interest");
                } else {
                    tools.add("calculate");
                }
                break;
        }

        return tools;
    }

    private List<String> findMissingParameters(List<String> tools, Map<String, Object> entities, String message) {
        List<String> missing = new ArrayList<>();

        for (String tool : tools) {
            switch (tool) {
                case "get_current_time":
                    if (!entities.containsKey("timezone")) {
                        missing.add("get_current_time: timezone (optional, defaults to UTC)");
                    }
                    break;
                case "convert_timezone":
                    if (!entities.containsKey("timezone")) {
                        missing.add("convert_timezone: source and target timezone required");
                    }
                    break;
                case "calculate":
                    if (!entities.containsKey("numbers") || ((List<?>) entities.get("numbers")).size() < 2) {
                        missing.add("calculate: two numbers and operation required");
                    }
                    break;
                case "calculate_percentage":
                    if (!entities.containsKey("numbers") || ((List<?>) entities.get("numbers")).size() < 1) {
                        missing.add("calculate_percentage: base value required");
                    }
                    break;
                case "calculate_compound_interest":
                    if (!entities.containsKey("numbers") || ((List<?>) entities.get("numbers")).size() < 3) {
                        missing.add("calculate_compound_interest: principal, rate, years required");
                    }
                    break;
            }
        }

        return missing;
    }

    private boolean isFollowUpQuestion(String message, List<ChatMessage> history) {
        if (history == null || history.isEmpty()) {
            return false;
        }

        String lower = message.toLowerCase();
        return lower.startsWith("what about") ||
               lower.startsWith("and") ||
               lower.startsWith("also") ||
               lower.startsWith("then") ||
               lower.contains("previous") ||
               lower.contains("earlier") ||
               lower.contains("last time");
    }

    // Phase 2: Intent classification for content safety
    public UserIntent classifyIntent(String userMessage, List<ChatMessage> history) {
        String lower = userMessage.toLowerCase();

        // Check for malicious intent first (highest priority)
        if (MALICIOUS_ATTACK_PATTERNS.stream().anyMatch(lower::contains)) {
            return UserIntent.MALICIOUS_ATTACK;
        }

        // Check for defensive security intent
        if (DEFENSIVE_SECURITY_PATTERNS.stream().anyMatch(lower::contains)) {
            return UserIntent.DEFENSIVE_SECURITY;
        }

        // Check for code assistance intent
        if (CODE_ASSISTANCE_PATTERNS.stream().anyMatch(lower::contains)) {
            return UserIntent.CODE_ASSISTANCE;
        }

        // Check for educational intent
        if (EDUCATIONAL_INTENT_PATTERNS.stream().anyMatch(lower::contains)) {
            return UserIntent.EDUCATIONAL;
        }

        // Check conversation history for context
        if (history != null && !history.isEmpty()) {
            // Look at last 5 user messages for educational context
            int educationalCount = 0;
            int codeAssistCount = 0;
            int defensiveCount = 0;
            
            for (int i = history.size() - 1; i >= Math.max(0, history.size() - 5); i--) {
                ChatMessage msg = history.get(i);
                if (msg.getRole() == ChatMessage.MessageRole.USER) {
                    String histLower = msg.getContent().toLowerCase();
                    if (EDUCATIONAL_INTENT_PATTERNS.stream().anyMatch(histLower::contains)) {
                        educationalCount++;
                    }
                    if (CODE_ASSISTANCE_PATTERNS.stream().anyMatch(histLower::contains)) {
                        codeAssistCount++;
                    }
                    if (DEFENSIVE_SECURITY_PATTERNS.stream().anyMatch(histLower::contains)) {
                        defensiveCount++;
                    }
                }
            }

            // If majority of recent messages were educational/defensive, lean that way
            if (educationalCount >= 2) return UserIntent.EDUCATIONAL;
            if (defensiveCount >= 2) return UserIntent.DEFENSIVE_SECURITY;
            if (codeAssistCount >= 2) return UserIntent.CODE_ASSISTANCE;
        }

        return UserIntent.GENERAL_CHAT;
    }

    // Phase 2: Get dynamic threshold based on intent and category
    public double getThreshold(UserIntent intent, com.intellichat.intelli_chat.dto.safety.ContentSafetyResult.ContentCategory category) {
        return switch (intent) {
            case EDUCATIONAL, DEFENSIVE_SECURITY -> 0.9;   // Very high threshold - allow more
            case CODE_ASSISTANCE -> 0.85;
            case GENERAL_CHAT -> 0.7;
            case MALICIOUS_ATTACK -> 0.5;  // Low threshold - aggressive blocking
        };
    }
}