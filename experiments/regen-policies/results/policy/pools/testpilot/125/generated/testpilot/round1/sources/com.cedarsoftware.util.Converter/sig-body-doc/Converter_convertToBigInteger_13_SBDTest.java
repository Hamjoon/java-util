package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigInteger_13_SBDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigInteger(null));

        // empty string should be treated as zero
        assertEquals("empty string must become BigInteger.ZERO",
                BigInteger.ZERO, Converter.convertToBigInteger(""));

        // plain numeric string
        assertEquals("numeric string conversion failed",
                new BigInteger("12345678901234567890"),
                Converter.convertToBigInteger("12345678901234567890"));

        // negative numeric string
        assertEquals("negative numeric string conversion failed",
                new BigInteger("-42"),
                Converter.convertToBigInteger("-42"));

        // Integer instance
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(42),
                Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long instance
        assertEquals("Long conversion failed",
                BigInteger.valueOf(Long.MAX_VALUE),
                Converter.convertToBigInteger(Long.valueOf(Long.MAX_VALUE)));

        // BigDecimal instance (fractional part should be discarded)
        assertEquals("BigDecimal conversion failed",
                new BigInteger("12345"),
                Converter.convertToBigInteger(new BigDecimal("12345.678")));

        // BigInteger instance should be returned unchanged (same reference)
        BigInteger original = new BigInteger("999");
        assertSame("BigInteger instance should be returned unchanged",
                original,
                Converter.convertToBigInteger(original));
    }
}
