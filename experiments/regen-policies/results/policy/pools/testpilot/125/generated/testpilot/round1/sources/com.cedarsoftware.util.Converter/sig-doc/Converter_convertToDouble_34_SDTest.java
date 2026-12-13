package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_34_SDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToDouble(null));

        // Numeric types
        assertEquals("Integer conversion failed", 5.0, Converter.convertToDouble(5).doubleValue(), 0.000001);
        assertEquals("Long conversion failed", 1234567890123.0, Converter.convertToDouble(1234567890123L).doubleValue(), 0.000001);
        assertEquals("Float conversion failed", 3.14, Converter.convertToDouble(3.14f).doubleValue(), 0.000001);
        assertEquals("Double conversion failed", -2.71828, Converter.convertToDouble(-2.71828).doubleValue(), 0.000001);

        // String representations
        assertEquals("String integer conversion failed", 42.0, Converter.convertToDouble("42").doubleValue(), 0.000001);
        assertEquals("String decimal conversion failed", 0.00123, Converter.convertToDouble("0.00123").doubleValue(), 0.000001);
        assertEquals("String with whitespace conversion failed", 7.5, Converter.convertToDouble("  7.5  ").doubleValue(), 0.000001);

        // Boolean handling (true -> 1.0, false -> 0.0) – this is the behavior of Cedar's Converter
        assertEquals("Boolean true conversion failed", 1.0, Converter.convertToDouble(Boolean.TRUE).doubleValue(), 0.000001);
        assertEquals("Boolean false conversion failed", 0.0, Converter.convertToDouble(Boolean.FALSE).doubleValue(), 0.000001);
    }
}
