package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class Converter_convert2BigInteger_11_SDTest {

    @Test
    public void testConvert2BigInteger() {
        // null and empty string should yield 0
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // plain numeric strings
        assertEquals(new BigInteger("12345678901234567890"),
                Converter.convert2BigInteger("12345678901234567890"));
        assertEquals(new BigInteger("-987654321"),
                Converter.convert2BigInteger("-987654321"));

        // primitive wrapper types
        assertEquals(BigInteger.valueOf(42),
                Converter.convert2BigInteger(Integer.valueOf(42)));
        assertEquals(BigInteger.valueOf(1234567890123L),
                Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // already‑a‑BigInteger
        BigInteger bigInt = new BigInteger("99999999999999999999");
        assertEquals(bigInt, Converter.convert2BigInteger(bigInt));

        // BigDecimal – fractional part is discarded (truncation)
        assertEquals(new BigInteger("12345"),
                Converter.convert2BigInteger(new BigDecimal("12345.678")));

        // Double – also truncated to the integral part
        assertEquals(BigInteger.valueOf(12),
                Converter.convert2BigInteger(Double.valueOf(12.9)));
    }
}
