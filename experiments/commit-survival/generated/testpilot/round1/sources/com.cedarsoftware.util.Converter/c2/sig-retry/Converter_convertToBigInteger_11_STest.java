package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class Converter_convertToBigInteger_11_STest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // Already a BigInteger – should be returned unchanged (same instance)
        BigInteger original = new BigInteger("12345678901234567890");
        assertSame(original, Converter.convertToBigInteger(original));

        // Long conversion
        assertEquals(BigInteger.valueOf(123L), Converter.convertToBigInteger(Long.valueOf(123L)));

        // Integer conversion (including negative values)
        assertEquals(BigInteger.valueOf(-45), Converter.convertToBigInteger(Integer.valueOf(-45)));

        // Double conversion – exact integer value should be preserved
        assertEquals(BigInteger.valueOf(12), Converter.convertToBigInteger(Double.valueOf(12.0)));

        // String conversion
        assertEquals(new BigInteger("9876543210"), Converter.convertToBigInteger("9876543210"));

        // String without surrounding whitespace should be trimmed and converted
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger("42"));

        // Whitespace‑only or whitespace‑padded strings are not parseable and should throw NumberFormatException
        try {
            Converter.convertToBigInteger(" 42 ");
            fail("Expected NumberFormatException for whitespace‑padded string");
        } catch (NumberFormatException expected) {
            // expected exception
        }

        // Invalid numeric string should result in NumberFormatException
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
