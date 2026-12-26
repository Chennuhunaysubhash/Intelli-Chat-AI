package com.intellichat.intelli_chat.tool;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorToolsTest {

    private final CalculatorTools calculatorTools = new CalculatorTools();

    @Test
    void calculate_ShouldAddTwoNumbers() {
        String result = calculatorTools.calculate(10, 5, "add");

        assertEquals("15", result);
    }

    @Test
    void calculate_ShouldSubtractTwoNumbers() {
        String result = calculatorTools.calculate(10, 5, "subtract");

        assertEquals("5", result);
    }

    @Test
    void calculate_ShouldMultiplyTwoNumbers() {
        String result = calculatorTools.calculate(10, 5, "multiply");

        assertEquals("50", result);
    }

    @Test
    void calculate_ShouldDivideTwoNumbers() {
        String result = calculatorTools.calculate(10, 5, "divide");

        assertEquals("2", result);
    }

    @Test
    void calculate_ShouldHandleDecimalResults() {
        String result = calculatorTools.calculate(10, 4, "divide");

        assertTrue(result.contains("2.5"));
    }

    @Test
    void calculate_ShouldReturnError_ForDivisionByZero() {
        String result = calculatorTools.calculate(10, 0, "divide");

        assertTrue(result.startsWith("Error:"));
        assertTrue(result.contains("Division by zero"));
    }

    @Test
    void calculate_ShouldReturnError_ForUnknownOperation() {
        String result = calculatorTools.calculate(10, 5, "modulo");

        assertTrue(result.startsWith("Error:"));
        assertTrue(result.contains("Unknown operation"));
    }

    @Test
    void calculate_ShouldAcceptSymbolOperators() {
        assertEquals("15", calculatorTools.calculate(10, 5, "+"));
        assertEquals("5", calculatorTools.calculate(10, 5, "-"));
        assertEquals("50", calculatorTools.calculate(10, 5, "*"));
        assertEquals("2", calculatorTools.calculate(10, 5, "/"));
    }

    @Test
    void calculatePercentage_ShouldCalculatePercentageOfBase() {
        String result = calculatorTools.calculatePercentage(100, 15, "of", 0);

        assertEquals("15", result);
    }

    @Test
    void calculatePercentage_ShouldCalculatePercentageChange() {
        String result = calculatorTools.calculatePercentage(100, 150, "change", 150);

        assertEquals("50%", result);
    }

    @Test
    void calculatePercentage_ShouldReturnError_ForChangeFromZero() {
        String result = calculatorTools.calculatePercentage(0, 10, "change", 10);

        assertTrue(result.startsWith("Error:"));
        assertTrue(result.contains("percentage change from zero"));
    }

    @Test
    void calculatePercentage_ShouldDefaultToOf_WhenOperationIsNull() {
        String result = calculatorTools.calculatePercentage(100, 20, null, 0);

        assertEquals("20", result);
    }

    @Test
    void calculateCompoundInterest_ShouldCalculateCorrectly() {
        String result = calculatorTools.calculateCompoundInterest(1000, 5, 1, 12);

        assertNotNull(result);
        assertTrue(result.contains("Final Amount:"));
        assertTrue(result.contains("Interest Earned:"));
    }

    @Test
    void calculateCompoundInterest_ShouldUseDefaultFrequency_WhenZero() {
        String result = calculatorTools.calculateCompoundInterest(1000, 5, 1, 0);

        assertNotNull(result);
        assertTrue(result.contains("Final Amount:"));
    }

    @Test
    void calculateCompoundInterest_ShouldHandleYearlyCompounding() {
        String result = calculatorTools.calculateCompoundInterest(1000, 10, 1, 1);

        assertNotNull(result);
        assertTrue(result.contains("Final Amount:"));
    }
}