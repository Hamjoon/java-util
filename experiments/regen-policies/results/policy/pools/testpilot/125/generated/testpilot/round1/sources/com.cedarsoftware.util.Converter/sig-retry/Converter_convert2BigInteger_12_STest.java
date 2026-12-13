package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_12_STest {

    @Test
    public void testConvert2BigInteger() {
        // null input should return BigInteger.ZERO (current implementation behavior)
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(null));

        // Integer → BigInteger
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(123));

        // Long → BigInteger
        assertEquals(BigInteger.valueOf(123L), Converter.convert2BigInteger(123L));

        // Double → BigInteger (fractional part is discarded)
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(123.45));

        // String containing a valid integer representation → BigInteger
        assertEquals(new BigInteger("678"), Converter.convert2BigInteger("678"));

        // Already a BigInteger → same value
        BigInteger original = new BigInteger("999");
        assertEquals(original, Converter.convert2BigInteger(original));

        // Invalid numeric string should return null (current implementation behavior)
        assertNull(Converter.convert2BigInteger("not-a-number"));
    }
}
