package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigInteger_13_SDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // empty string should be treated as zero
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));

        // plain numeric string
        assertEquals(new BigInteger("12345"), Converter.convertToBigInteger("12345"));

        // Integer
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convertToBigInteger(Long.valueOf(1234567890123L)));

        // Double (integral value)
        assertEquals(BigInteger.valueOf(12), Converter.convertToBigInteger(Double.valueOf(12.0)));

        // BigInteger (should be unchanged)
        BigInteger bi = new BigInteger("999999999999999999");
        assertEquals(bi, Converter.convertToBigInteger(bi));

        // BigDecimal (fractional part ignored)
        BigDecimal bd = new BigDecimal("9876543210.0");
        assertEquals(new BigInteger("9876543210"), Converter.convertToBigInteger(bd));

        // Object with a numeric toString()
        Object numericToString = new Object() {
            @Override public String toString() { return "777"; }
        };
        assertEquals(BigInteger.valueOf(777), Converter.convertToBigInteger(numericToString));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
