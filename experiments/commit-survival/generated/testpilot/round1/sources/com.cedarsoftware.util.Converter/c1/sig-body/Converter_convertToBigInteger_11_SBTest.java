package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

public class Converter_convertToBigInteger_11_SBTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToBigInteger(null));

        // BigInteger input should be returned unchanged (same instance)
        BigInteger original = new BigInteger("12345678901234567890");
        assertSame("BigInteger should be returned unchanged", original,
                Converter.convertToBigInteger(original));

        // Integer conversion
        Integer intVal = -7;
        assertEquals("Integer conversion failed",
                BigInteger.valueOf(intVal.longValue()),
                Converter.convertToBigInteger(intVal));

        // Long conversion
        Long longVal = 42L;
        assertEquals("Long conversion failed",
                BigInteger.valueOf(longVal),
                Converter.convertToBigInteger(longVal));

        // String conversion (numeric string)
        String numericString = "9876543210";
        assertEquals("String conversion failed",
                new BigInteger(numericString),
                Converter.convertToBigInteger(numericString));

        // Invalid String should result in a NumberFormatException (or IllegalArgumentException)
        try {
            Converter.convertToBigInteger("not-a-number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            // Accept either NumberFormatException or IllegalArgumentException as the contract‑defined failure
            assertTrue("Unexpected exception type",
                    e instanceof NumberFormatException || e instanceof IllegalArgumentException);
        }
    }
}
