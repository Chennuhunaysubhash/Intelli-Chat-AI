package com.intellichat.intelli_chat.validation;

import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class ToolValidator {

    private static final Map<String, ToolSchema> TOOL_SCHEMAS = new HashMap<>();
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        "(?i)(\\b(union|select|insert|update|delete|drop|alter|create|exec|execute|script)\\b|[;'\"`])"
    );

    static {
        TOOL_SCHEMAS.put("get_current_time", new ToolSchema(
            "get_current_time",
            Map.of("timezone", "string"),
            List.of(),
            "Get current time in specified timezone"
        ));
        TOOL_SCHEMAS.put("convert_timezone", new ToolSchema(
            "convert_timezone",
            Map.of("sourceDateTime", "string", "sourceTimezone", "string", "targetTimezone", "string"),
            List.of("sourceDateTime", "sourceTimezone", "targetTimezone"),
            "Convert date/time between timezones"
        ));
        TOOL_SCHEMAS.put("get_timezone_offset", new ToolSchema(
            "get_timezone_offset",
            Map.of("timezone", "string"),
            List.of("timezone"),
            "Get UTC offset for timezone"
        ));
        TOOL_SCHEMAS.put("calculate", new ToolSchema(
            "calculate",
            Map.of("a", "number", "b", "number", "operation", "string"),
            List.of("a", "b", "operation"),
            "Basic arithmetic operations"
        ));
        TOOL_SCHEMAS.put("calculate_percentage", new ToolSchema(
            "calculate_percentage",
            Map.of("base", "number", "percentage", "number", "operation", "string", "newValue", "number"),
            List.of("base", "percentage"),
            "Percentage calculations"
        ));
        TOOL_SCHEMAS.put("calculate_compound_interest", new ToolSchema(
            "calculate_compound_interest",
            Map.of("principal", "number", "annualRate", "number", "years", "integer", "frequency", "integer"),
            List.of("principal", "annualRate", "years"),
            "Compound interest calculation"
        ));
    }

    public record ToolSchema(
        String name,
        Map<String, String> parameters,
        List<String> required,
        String description
    ) {}

    public record ValidationResult(
        boolean valid,
        String toolName,
        Map<String, Object> validatedArgs,
        List<String> errors,
        List<String> warnings
    ) {}

    public ValidationResult validate(String toolName, Map<String, Object> arguments, ContextAnalyzer.AnalysisResult context) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Map<String, Object> validatedArgs = new HashMap<>();

        ToolSchema schema = TOOL_SCHEMAS.get(toolName);
        if (schema == null) {
            errors.add("Unknown tool: " + toolName);
            return new ValidationResult(false, toolName, validatedArgs, errors, warnings);
        }

        for (String required : schema.required()) {
            if (!arguments.containsKey(required) || arguments.get(required) == null) {
                errors.add("Missing required parameter: " + required);
            }
        }

        for (Map.Entry<String, Object> entry : arguments.entrySet()) {
            String paramName = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof String str) {
                if (SQL_INJECTION_PATTERN.matcher(str).find()) {
                    errors.add("Potential injection attempt in parameter: " + paramName);
                }
            }

            if (value instanceof Number) {
                double num = ((Number) value).doubleValue();
                if (Double.isNaN(num) || Double.isInfinite(num)) {
                    errors.add("Invalid numeric value for parameter: " + paramName);
                }
            }

            validatedArgs.put(paramName, value);
        }

        if ("calculate".equals(toolName)) {
            String operation = (String) arguments.get("operation");
            if (operation != null && !Set.of("add", "subtract", "multiply", "divide", "+", "-", "*", "/").contains(operation.toLowerCase())) {
                errors.add("Invalid operation: " + operation);
            }
        }

        if ("calculate_compound_interest".equals(toolName)) {
            if (arguments.containsKey("years")) {
                int years = ((Number) arguments.get("years")).intValue();
                if (years <= 0 || years > 100) {
                    warnings.add("Years should be between 1 and 100");
                }
            }
        }

        boolean toolMatchesIntent = matchesIntent(toolName, context);
        if (!toolMatchesIntent && !context.referencedTools().isEmpty()) {
            warnings.add("Tool '" + toolName + "' may not match user intent: " + context.userIntent());
        }

        return new ValidationResult(
            errors.isEmpty(),
            toolName,
            validatedArgs,
            errors,
            warnings
        );
    }

    private boolean matchesIntent(String toolName, ContextAnalyzer.AnalysisResult context) {
        return context.referencedTools().contains(toolName) ||
               context.missingParameters().stream().anyMatch(p -> p.startsWith(toolName + ":"));
    }

    public ToolSchema getSchema(String toolName) {
        return TOOL_SCHEMAS.get(toolName);
    }

    public Set<String> getAvailableTools() {
        return TOOL_SCHEMAS.keySet();
    }
}