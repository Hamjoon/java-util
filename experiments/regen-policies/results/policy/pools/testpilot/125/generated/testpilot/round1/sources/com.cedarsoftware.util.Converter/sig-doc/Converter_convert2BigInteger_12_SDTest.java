package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convert2BigInteger_12_SDTest {

    @Test
    public void testConvert2BigInteger() {
        // null and empty string should yield 0
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // primitive wrapper types
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // numeric strings
        assertEquals(new BigInteger("9876543210"), Converter.convert2BigInteger("9876543210"));

        // already a BigInteger
        BigInteger negative = new BigInteger("-555555555555555555555");
        assertEquals(negative, Converter.convert2BigInteger(negative));

        // BigDecimal – conversion drops the fractional part (same as BigDecimal.toBigInteger())
        BigDecimal bd = new BigDecimal("12345.6789");
        assertEquals(new BigInteger("12345"), Converter.convert2BigInteger(bd));

        // Double – conversion also drops the fractional part
        assertEquals(BigInteger.valueOf(12), Converter.convert2BigInteger(12.9));
    }
}
