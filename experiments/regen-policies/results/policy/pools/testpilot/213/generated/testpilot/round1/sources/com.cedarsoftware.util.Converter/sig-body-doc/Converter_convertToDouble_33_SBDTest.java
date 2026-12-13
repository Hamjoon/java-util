package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convertToDouble(Object)}.
 */
public class Converter_convertToDouble_33_SBDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToDouble(null));

        // primitive wrapper types
        assertEquals("Integer conversion failed",
                Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));
        assertEquals("Long conversion failed",
                Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));
        assertEquals("Float conversion failed",
                Double.valueOf(2.718f), Converter.convertToDouble(Float.valueOf(2.718f)));
        assertEquals("Double conversion failed",
                Double.valueOf(3.1415), Converter.convertToDouble(Double.valueOf(3.1415)));

        // String containing a numeric value
        assertEquals("String conversion failed",
                Double.valueOf(-99.99), Converter.convertToDouble("-99.99"));

        // BigDecimal – use a delta because of possible binary rounding differences
        BigDecimal bd = new BigDecimal("123.456");
        Double result = Converter.convertToDouble(bd);
        assertNotNull("BigDecimal conversion returned null", result);
        assertEquals("BigDecimal conversion failed", 123.456, result, 0.000001);
    }
}
