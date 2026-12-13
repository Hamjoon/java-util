package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class Converter_convertToBigInteger_12_SBTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null input should produce null", Converter.convertToBigInteger(null));

        // primitive numeric types
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(123),
                Converter.convertToBigInteger(123));

        assertEquals("Long conversion failed",
                BigInteger.valueOf(456L),
                Converter.convertToBigInteger(456L));

        // floating‑point numbers are truncated toward zero
        assertEquals("Double conversion failed (truncation expected)",
                BigInteger.valueOf(12),
                Converter.convertToBigInteger(12.34));

        // String representations
        assertEquals("String numeric conversion failed",
                new BigInteger("789"),
                Converter.convertToBigInteger("789"));

        // String with surrounding whitespace – the current implementation does NOT trim,
        // so we expect a NumberFormatException
        try {
            Converter.convertToBigInteger(" 10 ");
            fail("Expected NumberFormatException for whitespace‑surrounded numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }

        // Already a BigInteger – should return an equal value
        BigInteger original = new BigInteger("999");
        assertEquals("BigInteger input should be returned unchanged",
                original,
                Converter.convertToBigInteger(original));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convertToBigInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
