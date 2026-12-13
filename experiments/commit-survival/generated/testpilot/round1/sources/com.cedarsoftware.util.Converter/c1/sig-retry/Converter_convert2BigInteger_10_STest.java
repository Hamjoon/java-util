package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_STest {

    @Test
    public void testConvert2BigInteger() {
        // null input should return BigInteger.ZERO (as per current Converter implementation)
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // Already a BigInteger – should be returned equal (reference equality not guaranteed)
        BigInteger bi = new BigInteger("12345678901234567890");
        assertEquals(bi, Converter.convert2BigInteger(bi));

        // Primitive wrapper numbers
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));
        assertEquals(BigInteger.valueOf(0), Converter.convert2BigInteger(Byte.valueOf((byte)0)));
        assertEquals(BigInteger.valueOf(-7), Converter.convert2BigInteger(Short.valueOf((short)-7)));

        // Double – fractional part is discarded (truncation)
        assertEquals(BigInteger.valueOf(12), Converter.convert2BigInteger(Double.valueOf(12.99)));
        assertEquals(BigInteger.valueOf(-5), Converter.convert2BigInteger(Double.valueOf(-5.01)));

        // BigDecimal – conversion uses the integral part only
        assertEquals(BigInteger.valueOf(99), Converter.convert2BigInteger(new BigDecimal("99.999")));
        assertEquals(BigInteger.valueOf(-100), Converter.convert2BigInteger(new BigDecimal("-100.001")));

        // String representations (including surrounding whitespace)
        assertEquals(BigInteger.valueOf(777), Converter.convert2BigInteger("777"));
        assertEquals(BigInteger.valueOf(-888), Converter.convert2BigInteger("   -888   "));
        assertEquals(BigInteger.valueOf(0), Converter.convert2BigInteger("0"));

        // Boolean values – true => 1, false => 0
        assertEquals(BigInteger.ONE, Converter.convert2BigInteger(Boolean.TRUE));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(Boolean.FALSE));

        // Unsupported type – should return null rather than throwing
        assertNull(Converter.convert2BigInteger(new Object()));
    }
}
