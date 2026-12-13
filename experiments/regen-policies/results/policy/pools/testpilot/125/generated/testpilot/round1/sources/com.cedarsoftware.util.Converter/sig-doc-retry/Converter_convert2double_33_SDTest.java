package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convert2double(Object)}.
 */
public class Converter_convert2double_33_SDTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // primitive wrapper types
        assertEquals(42.0, Converter.convert2double(Integer.valueOf(42)), 0.0);
        assertEquals(3.14, Converter.convert2double(Double.valueOf(3.14)), 0.0);
        // Long values are converted to their exact double representation
        assertEquals(-5.0, Converter.convert2double(Long.valueOf(-5L)), 0.0);

        // String containing a valid number
        assertEquals(-5.5, Converter.convert2double("-5.5"), 0.0);

        // BigDecimal should be handled correctly
        assertEquals(123.0, Converter.convert2double(new BigDecimal("123")), 0.0);

        // Booleans – true maps to 1.0, false maps to 0.0 (the library’s documented behaviour)
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // An arbitrary object whose toString() returns a numeric value
        Object numericToString = new Object() {
            @Override public String toString() { return "7.77"; }
        };
        assertEquals(7.77, Converter.convert2double(numericToString), 0.0);

        // Invalid numeric string should result in NumberFormatException
        try {
            Converter.convert2double("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
