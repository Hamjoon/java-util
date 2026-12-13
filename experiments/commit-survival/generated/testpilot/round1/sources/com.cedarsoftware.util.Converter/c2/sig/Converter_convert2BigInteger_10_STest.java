package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2BigInteger_10_STest {

    @Test
    public void testConvert2BigInteger() {
        // null input should return null
        assertNull(Converter.convert2BigInteger(null));

        // Already a BigInteger should be returned unchanged (same instance)
        BigInteger original = new BigInteger("42");
        assertSame(original, Converter.convert2BigInteger(original));

        // Integer conversion
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(Integer.valueOf(123)));

        // Long conversion
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convert2BigInteger(Long.valueOf(1234567890123L)));

        // Double conversion – fractional part is discarded (truncated)
        assertEquals(BigInteger.valueOf(123), Converter.convert2BigInteger(Double.valueOf(123.999)));

        // String numeric conversion (large value)
        String bigNumberStr = "123456789012345678901234567890";
        assertEquals(new BigInteger(bigNumberStr), Converter.convert2BigInteger(bigNumberStr));

        // Boolean conversion
        assertEquals(BigInteger.ONE, Converter.convert2BigInteger(Boolean.TRUE));
        assertEquals(BigInteger.ZERO, Converter.convert2BigInteger(Boolean.FALSE));

        // Invalid numeric string should result in NumberFormatException
        try {
            Converter.convert2BigInteger("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
