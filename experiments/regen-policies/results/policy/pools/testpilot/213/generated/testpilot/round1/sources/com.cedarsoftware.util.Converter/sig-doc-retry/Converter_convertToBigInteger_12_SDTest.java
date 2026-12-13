package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

public class Converter_convertToBigInteger_12_SDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // empty string should be treated as zero
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));

        // primitive numeric types
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(42));
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convertToBigInteger(1234567890123L));
        assertEquals(BigInteger.valueOf(12), Converter.convertToBigInteger(12.34)); // truncates toward zero

        // numeric strings
        assertEquals(new BigInteger("9876543210"), Converter.convertToBigInteger("9876543210"));

        // already a BigInteger – should return the same instance
        BigInteger bi = new BigInteger("555");
        assertSame(bi, Converter.convertToBigInteger(bi));

        // BigDecimal – should be converted by discarding the fractional part
        BigDecimal bd = new BigDecimal("12345.678");
        assertEquals(new BigInteger("12345"), Converter.convertToBigInteger(bd));

        // invalid string should throw IllegalArgumentException
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
