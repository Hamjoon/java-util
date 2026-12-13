package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.floatingPointToBigInteger(Object, Converter)
 */
public class NumberConversions_floatingPointToBigInteger_21_STest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Arrange: create a mock Converter (not used by the method for pure numeric types)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Test data: various floating‑point representations
        Object[] inputs = new Object[] {
                Double.valueOf(123.456),          // Double
                Float.valueOf(-78.9f),            // Float (negative)
                new BigDecimal("9999999999.999") // BigDecimal with large integer part
        };

        // Expected results: conversion should truncate toward zero
        BigInteger[] expected = new BigInteger[] {
                BigInteger.valueOf(123),
                BigInteger.valueOf(-78),
                new BigInteger("9999999999")
        };

        // Act & Assert
        for (int i = 0; i < inputs.length; i++) {
            Object from = inputs[i];
            BigInteger result = NumberConversions.floatingPointToBigInteger(from, mockConverter);
            assertEquals("Conversion of " + from.getClass().getSimpleName() + " failed", expected[i], result);
        }
    }
}
