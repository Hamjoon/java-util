package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_SDTest {

    @Test
    public void testConvert2BigInteger() {
        // null and empty string should yield 0
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // String containing a valid integer
        assertEquals(new BigInteger("123"), Converter.convert2BigInteger("123"));

        // Primitive wrapper numbers
        assertEquals(BigInteger.valueOf(45), Converter.convert2BigInteger(Integer.valueOf(45)));
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // Floating point numbers are truncated toward zero
        assertEquals(BigInteger.valueOf(12), Converter.convert2BigInteger(Double.valueOf(12.34)));
        assertEquals(BigInteger.valueOf(-7), Converter.convert2BigInteger(Float.valueOf(-7.89f)));

        // Existing BigInteger is returned unchanged
        BigInteger bigInt = new BigInteger("999999999999999999999");
        assertEquals(bigInt, Converter.convert2BigInteger(bigInt));

        // BigDecimal is converted by discarding the fractional part
        assertEquals(BigInteger.valueOf(99), Converter.convert2BigInteger(new BigDecimal("99.99")));
        assertEquals(BigInteger.valueOf(-100), Converter.convert2BigInteger(new BigDecimal("-100.001")));
    }
}
