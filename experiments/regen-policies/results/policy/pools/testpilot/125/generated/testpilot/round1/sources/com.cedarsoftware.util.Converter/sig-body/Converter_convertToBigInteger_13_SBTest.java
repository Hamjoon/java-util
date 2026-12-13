package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigInteger;

public class Converter_convertToBigInteger_13_SBTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // Integer conversion
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long conversion
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convertToBigInteger(Long.valueOf(1234567890123L)));

        // String numeric conversion
        String bigNumStr = "123456789012345678901234567890";
        assertEquals(new BigInteger(bigNumStr), Converter.convertToBigInteger(bigNumStr));

        // BigInteger input should be returned unchanged (or equal)
        BigInteger original = new BigInteger("98765432109876543210");
        assertEquals(original, Converter.convertToBigInteger(original));

        // Invalid string should cause an IllegalArgumentException (or a subclass thereof)
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
