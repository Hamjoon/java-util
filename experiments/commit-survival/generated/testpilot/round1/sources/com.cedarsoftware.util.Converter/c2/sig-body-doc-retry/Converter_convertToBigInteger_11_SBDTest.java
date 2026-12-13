package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convertToBigInteger_11_SBDTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // empty string should be treated as zero
        assertEquals(BigInteger.ZERO, Converter.convertToBigInteger(""));

        // plain numeric string
        assertEquals(new BigInteger("12345678901234567890"),
                     Converter.convertToBigInteger("12345678901234567890"));

        // Integer input
        assertEquals(BigInteger.valueOf(42),
                     Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long input
        assertEquals(BigInteger.valueOf(9876543210L),
                     Converter.convertToBigInteger(Long.valueOf(9876543210L)));

        // BigInteger input should be returned unchanged (equal value)
        BigInteger bi = new BigInteger("112233445566778899");
        assertEquals(bi, Converter.convertToBigInteger(bi));

        // BigDecimal input – conversion should drop the fractional part (floor)
        BigDecimal bd = new BigDecimal("12345.987");
        assertEquals(new BigInteger("12345"),
                     Converter.convertToBigInteger(bd));

        // Double input – conversion should truncate toward zero
        Double d = Double.valueOf(77.99);
        assertEquals(BigInteger.valueOf(77),
                     Converter.convertToBigInteger(d));

        // Custom object with a meaningful toString()
        class Custom {
            @Override
            public String toString() {
                return "5555";
            }
        }
        // Converter does not support direct conversion from arbitrary objects,
        // so we convert via the object's string representation.
        Custom custom = new Custom();
        assertEquals(new BigInteger("5555"),
                     Converter.convertToBigInteger(custom.toString()));
    }
}
