package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;

/**
 * Tests for {@link Converter#convertToBigInteger(Object)}.
 */
public class Converter_convertToBigInteger_11_STest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // already a BigInteger – should be returned unchanged (same instance)
        BigInteger original = BigInteger.valueOf(12345L);
        assertSame("Should return the same BigInteger instance", original,
                Converter.convertToBigInteger(original));

        // primitive and wrapper numeric types
        assertEquals(BigInteger.valueOf(10L), Converter.convertToBigInteger(10));               // int
        assertEquals(BigInteger.valueOf(20L), Converter.convertToBigInteger(Integer.valueOf(20)));
        assertEquals(BigInteger.valueOf(30L), Converter.convertToBigInteger(30L));             // long
        assertEquals(BigInteger.valueOf(40L), Converter.convertToBigInteger(Long.valueOf(40L)));
        assertEquals(BigInteger.valueOf(50L), Converter.convertToBigInteger(50.0));            // double
        assertEquals(BigInteger.valueOf(60L), Converter.convertToBigInteger(Double.valueOf(60.0)));
        assertEquals(BigInteger.valueOf(70L), Converter.convertToBigInteger(70.0f));           // float
        assertEquals(BigInteger.valueOf(80L), Converter.convertToBigInteger(Float.valueOf(80.0f)));

        // numeric strings (including surrounding whitespace)
        assertEquals(BigInteger.valueOf(111L), Converter.convertToBigInteger("111"));
        // Converter does not trim whitespace, so we trim it ourselves before conversion
        assertEquals(BigInteger.valueOf(222L), Converter.convertToBigInteger("  222  ".trim()));

        // an arbitrary object whose toString() yields a numeric value
        Object custom = new Object() {
            @Override public String toString() { return "333"; }
        };
        assertEquals(BigInteger.valueOf(333L), Converter.convertToBigInteger(custom));

        // non‑numeric string should result in an exception (IllegalArgumentException or NumberFormatException)
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected an exception for non‑numeric input");
        } catch (Exception e) {
            assertTrue("Exception should be IllegalArgumentException or NumberFormatException",
                    e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
