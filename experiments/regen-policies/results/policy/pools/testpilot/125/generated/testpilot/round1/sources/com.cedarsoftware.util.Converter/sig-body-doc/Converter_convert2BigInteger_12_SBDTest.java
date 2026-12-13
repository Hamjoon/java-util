package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_12_SBDTest {

    @Test
    public void testConvert2BigInteger() {
        // null should be converted to BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // empty string should be converted to BigInteger.ZERO
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(""));

        // numeric String
        assertEquals(new BigInteger("12345"), Converter.convert2BigInteger("12345"));

        // Integer value
        assertEquals(BigInteger.valueOf(42), Converter.convert2BigInteger(Integer.valueOf(42)));

        // Long value
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // Negative number as String
        assertEquals(new BigInteger("-999"), Converter.convert2BigInteger("-999"));

        // Already a BigInteger – should be returned unchanged (same instance)
        BigInteger original = new BigInteger("98765432109876543210");
        assertSame(original, Converter.convert2BigInteger(original));
    }
}
