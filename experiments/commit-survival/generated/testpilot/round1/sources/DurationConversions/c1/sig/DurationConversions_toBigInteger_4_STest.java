package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;

/**
 * Tests for {@link DurationConversions#toBigInteger(Object, Converter)}.
 */
public class DurationConversions_toBigInteger_4_STest {

    @Test
    public void testToBigInteger() {
        // Create a mock Converter – the method under test should not need to delegate to it
        // for the simple types we are exercising.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Already a BigInteger – should be returned unchanged.
        BigInteger bi = new BigInteger("12345678901234567890");
        assertSame("When the source is a BigInteger the same instance should be returned",
                bi, DurationConversions.toBigInteger(bi, mockConverter));

        // 2. String representation of a number – should be parsed.
        String numericString = "9876543210";
        BigInteger fromString = DurationConversions.toBigInteger(numericString, mockConverter);
        assertEquals("String should be parsed to the correct BigInteger value",
                new BigInteger(numericString), fromString);

        // 3. Long value – should be converted to a BigInteger with the same numeric value.
        Long longValue = 42L;
        BigInteger fromLong = DurationConversions.toBigInteger(longValue, mockConverter);
        assertEquals("Long should be converted to a BigInteger with the same value",
                BigInteger.valueOf(longValue), fromLong);

        // Verify that the mock Converter was never invoked – the conversion logic should be self‑contained.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
