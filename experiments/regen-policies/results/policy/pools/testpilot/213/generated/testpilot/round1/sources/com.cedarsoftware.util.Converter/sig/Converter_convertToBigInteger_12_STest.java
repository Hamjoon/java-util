package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class Converter_convertToBigInteger_12_STest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // Integer conversion
        assertEquals(BigInteger.valueOf(42), Converter.convertToBigInteger(Integer.valueOf(42)));

        // Long conversion
        assertEquals(BigInteger.valueOf(1234567890123L), Converter.convertToBigInteger(Long.valueOf(1234567890123L)));

        // Double conversion – should truncate toward zero
        assertEquals(BigInteger.valueOf(12), Converter.convertToBigInteger(Double.valueOf(12.9)));

        // String numeric conversion
        assertEquals(new BigInteger("9876543210"), Converter.convertToBigInteger("9876543210"));

        // BigInteger input should be returned unchanged (same instance)
        BigInteger original = new BigInteger("555");
        assertSame(original, Converter.convertToBigInteger(original));

        // Unsupported type should throw IllegalArgumentException
        try {
            Converter.convertToBigInteger(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
