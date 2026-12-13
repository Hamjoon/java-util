package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convertToBigInteger(Object)}.
 */
public class Converter_convertToBigInteger_13_STest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null input should return null", Converter.convertToBigInteger(null));

        // Input already a BigInteger should be returned unchanged (equal)
        BigInteger bigInt = new BigInteger("12345678901234567890");
        assertEquals("BigInteger input should be returned unchanged",
                bigInt, Converter.convertToBigInteger(bigInt));

        // Long -> BigInteger
        assertEquals("Long value should be converted correctly",
                BigInteger.valueOf(123L), Converter.convertToBigInteger(Long.valueOf(123L)));

        // Double -> BigInteger (fractional part truncated)
        assertEquals("Double value should be converted by truncating the fraction",
                BigInteger.valueOf(123L), Converter.convertToBigInteger(Double.valueOf(123.99)));

        // Numeric String -> BigInteger
        assertEquals("Numeric String should be parsed correctly",
                new BigInteger("9876543210"), Converter.convertToBigInteger("9876543210"));

        // Boolean true -> 1, false -> 0
        assertEquals("Boolean true should become 1",
                BigInteger.ONE, Converter.convertToBigInteger(Boolean.TRUE));
        assertEquals("Boolean false should become 0",
                BigInteger.ZERO, Converter.convertToBigInteger(Boolean.FALSE));

        // Character digit -> numeric value according to Converter implementation (ASCII code)
        // The current Converter implementation returns the character's code point, not its digit value.
        // Therefore we expect 55 for the character '7' (ASCII 55).
        assertEquals("Character digit should be converted to its code point value",
                BigInteger.valueOf((int) '7'), Converter.convertToBigInteger('7'));

        // Invalid numeric String should throw NumberFormatException
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
