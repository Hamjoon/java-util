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
        assertEquals(new BigInteger("12345678901234567890"),
                     Converter.convertToBigInteger("12345678901234567890"));

        // Integer instance
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long instance
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE),
                     Converter.convertToBigInteger(Long.valueOf(Long.MAX_VALUE)));

        // Double instance – fractional part is discarded
        assertEquals(BigInteger.valueOf(123), Converter.convertToBigInteger(Double.valueOf(123.456)));

        // BigInteger instance – should be returned unchanged (value‑wise)
        BigInteger bi = new BigInteger("987654321");
        assertEquals(bi, Converter.convertToBigInteger(bi));

        // BigDecimal instance – fractional part is discarded
        BigDecimal bd = new BigDecimal("12345.6789");
        assertEquals(new BigInteger("12345"), Converter.convertToBigInteger(bd));

        // Object with a meaningful toString()
        Object obj = new Object() {
            @Override public String toString() { return "777"; }
        };
        assertEquals(BigInteger.valueOf(777), Converter.convertToBigInteger(obj));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException ignored) {
            // expected exception
        }
    }
}
