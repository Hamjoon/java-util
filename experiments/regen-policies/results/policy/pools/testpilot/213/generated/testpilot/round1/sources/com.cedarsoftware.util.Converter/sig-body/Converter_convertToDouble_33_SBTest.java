package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToDouble(Object)}.
 */
public class Converter_convertToDouble_33_SBTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("null input should produce null", Converter.convertToDouble(null));

        // Numeric types
        assertEquals("Integer conversion", Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));
        assertEquals("Long conversion", Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));
        assertEquals("Float conversion", Double.valueOf(3.14f), Converter.convertToDouble(Float.valueOf(3.14f)));
        assertEquals("Double conversion", Double.valueOf(-0.001), Converter.convertToDouble(Double.valueOf(-0.001)));

        // String representations of numbers
        assertEquals("String numeric conversion", Double.valueOf(99.99), Converter.convertToDouble("99.99"));
        assertEquals("String with whitespace conversion", Double.valueOf(10.0), Converter.convertToDouble(" 10 "));

        // Invalid string should result in a conversion exception
        try {
            Converter.convertToDouble("not a number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            // The exact exception type may vary (NumberFormatException, IllegalArgumentException, etc.)
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NumberFormatException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)
            ));
        }
    }
}
