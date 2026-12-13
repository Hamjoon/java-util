package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigInteger_11_SDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // empty string should be treated as zero
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));

        // numeric string
        assertEquals(new BigInteger("12345678901234567890"), Converter.convertToBigInteger("12345678901234567890"));

        // Integer input
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long input
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convertToBigInteger(Long.valueOf(1234567890123L)));

        // Double that represents a whole number
        assertEquals(BigInteger.valueOf(12), Converter.convertToBigInteger(Double.valueOf(12.0)));

        // BigInteger input should be returned unchanged
        BigInteger bi = new BigInteger("98765432109876543210");
        assertSame(bi, Converter.convertToBigInteger(bi));

        // BigDecimal input that is an exact integer
        assertEquals(new BigInteger("5555555555"), Converter.convertToBigInteger(new BigDecimal("5555555555")));

        // Object with a toString that yields a numeric value
        Object custom = new Object() {
            @Override
            public String toString() {
                return "7777777";
            }
        };
        assertEquals(new BigInteger("7777777"), Converter.convertToBigInteger(custom));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convertToBigInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected
        }
    }
}
