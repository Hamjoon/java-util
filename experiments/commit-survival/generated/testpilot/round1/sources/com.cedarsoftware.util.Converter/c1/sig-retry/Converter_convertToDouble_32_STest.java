package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToDouble(Object)}.
 */
public class Converter_convertToDouble_32_STest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("null input", Converter.convertToDouble(null));

        // Already a Double – should be returned unchanged
        Double d = 123.456;
        assertSame("same Double instance", d, Converter.convertToDouble(d));

        // Integer → Double
        assertEquals("Integer conversion", Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));

        // Long → Double
        assertEquals("Long conversion", Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));

        // Float → Double (precision may be lost, but value should match)
        assertEquals("Float conversion", Double.valueOf(3.14f), Converter.convertToDouble(Float.valueOf(3.14f)));

        // Numeric String → Double
        assertEquals("String numeric (decimal)", Double.valueOf(99.99), Converter.convertToDouble("99.99"));
        assertEquals("String numeric (integer)", Double.valueOf(7.0), Converter.convertToDouble("7"));

        // Boolean → Double (true = 1.0, false = 0.0)
        assertEquals("Boolean true conversion", Double.valueOf(1.0), Converter.convertToDouble(Boolean.TRUE));
        assertEquals("Boolean false conversion", Double.valueOf(0.0), Converter.convertToDouble(Boolean.FALSE));

        // Non‑numeric String – Converter throws IllegalArgumentException
        try {
            Converter.convertToDouble("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
