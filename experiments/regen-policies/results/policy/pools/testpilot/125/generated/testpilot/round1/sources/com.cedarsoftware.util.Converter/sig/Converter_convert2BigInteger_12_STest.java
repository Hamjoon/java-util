package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_12_STest {

    @Test
    public void testConvert2BigInteger() {
        // null input should return null
        assertNull(Converter.convert2BigInteger(null));

        // Integer → BigInteger
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(123));

        // Long → BigInteger
        assertEquals(BigInteger.valueOf(123L), Converter.convert2BigInteger(123L));

        // Double → BigInteger (fractional part is discarded)
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(123.45));

        // String containing a valid integer representation → BigInteger
        assertEquals(new BigInteger("678"), Converter.convert2BigInteger("678"));

        // Already a BigInteger → same instance (or equal value)
        BigInteger original = new BigInteger("999");
        assertEquals(original, Converter.convert2BigInteger(original));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convert2BigInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected exception
        }
    }
}
