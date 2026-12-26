package com.intellichat.intelli_chat.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class CalculatorTools {

    @Tool(name = "calculate", description = "Perform basic arithmetic operations: add, subtract, multiply, divide")
    public String calculate(
            @ToolParam(description = "First number") double a,
            @ToolParam(description = "Second number") double b,
            @ToolParam(description = "Operation: 'add', 'subtract', 'multiply', 'divide'") String operation) {
        
        try {
            BigDecimal num1 = BigDecimal.valueOf(a);
            BigDecimal num2 = BigDecimal.valueOf(b);
            BigDecimal result;
            
            switch (operation.toLowerCase()) {
                case "add":
                case "+":
                    result = num1.add(num2);
                    break;
                case "subtract":
                case "-":
                    result = num1.subtract(num2);
                    break;
                case "multiply":
                case "*":
                    result = num1.multiply(num2);
                    break;
                case "divide":
                case "/":
                    if (num2.compareTo(BigDecimal.ZERO) == 0) {
                        return "Error: Division by zero is not allowed";
                    }
                    result = num1.divide(num2, 10, RoundingMode.HALF_UP);
                    break;
                default:
                    return "Error: Unknown operation '" + operation + "'. Supported: add, subtract, multiply, divide";
            }
            
            return stripTrailingZeros(result) + "";
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @Tool(name = "calculate_percentage", description = "Calculate percentage of a number or percentage change")
    public String calculatePercentage(
            @ToolParam(description = "Base value") double base,
            @ToolParam(description = "Percentage value (e.g., 15 for 15%)") double percentage,
            @ToolParam(description = "Operation: 'of' for percentage of base, 'change' for percentage change from base to new value") String operation,
            @ToolParam(description = "New value for percentage change calculation (required when operation='change')") double newValue) {
        
        String op = operation != null ? operation : "of";
        double newVal = newValue != 0 ? newValue : 0;
        
        try {
            BigDecimal baseBd = BigDecimal.valueOf(base);
            BigDecimal percentBd = BigDecimal.valueOf(percentage).divide(BigDecimal.valueOf(100));
            
            BigDecimal result;
            if ("change".equalsIgnoreCase(op)) {
                BigDecimal newValBd = BigDecimal.valueOf(newVal);
                if (baseBd.compareTo(BigDecimal.ZERO) == 0) {
                    return "Error: Cannot calculate percentage change from zero";
                }
                result = newValBd.subtract(baseBd).divide(baseBd, 10, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
                return stripTrailingZeros(result) + "%";
            } else {
                result = baseBd.multiply(percentBd);
                return stripTrailingZeros(result) + "";
            }
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @Tool(name = "calculate_compound_interest", description = "Calculate compound interest")
    public String calculateCompoundInterest(
            @ToolParam(description = "Principal amount") double principal,
            @ToolParam(description = "Annual interest rate (e.g., 5 for 5%)") double annualRate,
            @ToolParam(description = "Number of years") int years,
            @ToolParam(description = "Compounding frequency per year (1=annual, 4=quarterly, 12=monthly, 365=daily)") int frequency) {
        
        int freq = frequency > 0 ? frequency : 12;
        
        try {
            BigDecimal p = BigDecimal.valueOf(principal);
            BigDecimal r = BigDecimal.valueOf(annualRate).divide(BigDecimal.valueOf(100));
            BigDecimal n = BigDecimal.valueOf(freq);
            BigDecimal t = BigDecimal.valueOf(years);
            
            // A = P(1 + r/n)^(nt)
            BigDecimal ratePerPeriod = r.divide(n, 10, RoundingMode.HALF_UP);
            BigDecimal onePlusRate = BigDecimal.ONE.add(ratePerPeriod);
            BigDecimal exponent = n.multiply(t);
            
            double result = p.multiply(BigDecimal.valueOf(Math.pow(onePlusRate.doubleValue(), exponent.doubleValue()))).doubleValue();
            
            BigDecimal interest = BigDecimal.valueOf(result).subtract(p);
            
            return String.format("Final Amount: %.2f, Interest Earned: %.2f", result, interest.doubleValue());
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String stripTrailingZeros(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}