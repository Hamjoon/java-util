package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;

/**
 * Tests for {@link MapConversions#toBigInteger(Object, Converter)}.
 */
public class MapConversions_toBigInteger_10_SBTest {

    @Test
    public void testToBigInteger() {
        // a mock Converter – the implementation of toBigInteger does not need it for the
        // primitive / String cases we are exercising.
        Converter converter = Mockito.mock(Converter.class);

        // null input should return null
        assertNull("null input must produce null", MapConversions.toBigInteger(null, converter));

        // already a BigInteger – should be returned unchanged
        BigInteger original = new BigInteger("12345678901234567890");
        assertSame("BigInteger input must be returned unchanged", original,
                MapConversions.toBigInteger(original, converter));

        // Long → BigInteger
        assertEquals("Long conversion failed",
                BigInteger.valueOf(42L),
                MapConversions.toBigInteger(Long.valueOf(42L), converter));

        // Integer → BigInteger
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(7L),
                MapConversions.toBigInteger(Integer.valueOf(7), converter));

        // Numeric String → BigInteger
        assertEquals("String numeric conversion failed",
                BigInteger.valueOf(12345L),
                MapConversions.toBigInteger("12345", converter));

        // String with surrounding whitespace → BigInteger
        assertEquals("String with whitespace conversion failed",
                BigInteger.valueOf(99L),
                MapConversions.toBigInteger("  99  ", converter));

        // Non‑numeric String should throw NumberFormatException
        try {
            MapConversions.toBigInteger("abc", converter);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected outcome
        }
    }
}
