package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link BigDecimalConversions#toBigInteger(Object, Converter)}.
 */
public class BigDecimalConversions_toBigInteger_12_STest {

    @Test
    public void testNullInputThrowsNPE() {
        // Arrange – a mock Converter (not used for the simple cases we test)
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input should throw NullPointerException (current implementation behaviour)
        try {
            BigDecimalConversions.toBigInteger(null, converter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected outcome
        }
    }

    @Test
    public void testExactBigDecimalConversion() {
        Converter converter = Mockito.mock(Converter.class);

        // 2. BigDecimal with no fractional part
        BigDecimal bdExact = new BigDecimal("12345");
        BigInteger expectedExact = new BigInteger("12345");
        assertEquals("Exact BigDecimal should convert to identical BigInteger",
                expectedExact,
                BigDecimalConversions.toBigInteger(bdExact, converter));
    }

    @Test
    public void testFractionalBigDecimalTruncation() {
        Converter converter = Mockito.mock(Converter.class);

        // 3. BigDecimal with fractional part – should truncate (same as BigDecimal#toBigInteger)
        BigDecimal bdFraction = new BigDecimal("123.987");
        BigInteger expectedTruncated = new BigInteger("123");
        assertEquals("BigDecimal with fraction must be truncated",
                expectedTruncated,
                BigDecimalConversions.toBigInteger(bdFraction, converter));
    }

    @Test
    public void testStringConversion() {
        Converter converter = Mockito.mock(Converter.class);

        // 4. String representation of an integer
        String str = "9876543210";
        BigInteger expectedFromString = new BigInteger(str);
        assertEquals("String containing an integer should be parsed to BigInteger",
                expectedFromString,
                BigDecimalConversions.toBigInteger(str, converter));
    }

    @Test
    public void testIntegerConversion() {
        Converter converter = Mockito.mock(Converter.class);

        // 5. Integer (and other Number subclasses) should be converted directly
        Integer intVal = 42;
        BigInteger expectedFromInt = BigInteger.valueOf(42L);
        assertEquals("Integer should be converted to BigInteger with same value",
                expectedFromInt,
                BigDecimalConversions.toBigInteger(intVal, converter));
    }

    @Test
    public void testLongConversion() {
        Converter converter = Mockito.mock(Converter.class);

        // 6. Long value
        Long longVal = 9_223_372_036_854_775_807L; // Long.MAX_VALUE
        BigInteger expectedFromLong = BigInteger.valueOf(longVal);
        assertEquals("Long should be converted to BigInteger with same value",
                expectedFromLong,
                BigDecimalConversions.toBigInteger(longVal, converter));
    }
}
