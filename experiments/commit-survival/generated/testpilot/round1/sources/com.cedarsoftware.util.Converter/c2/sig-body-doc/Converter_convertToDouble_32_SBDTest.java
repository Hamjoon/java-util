package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SBDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToDouble(null));

        // primitive wrapper types
        assertEquals(Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));
        assertEquals(Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));
        assertEquals(Double.valueOf(3.14f), Converter.convertToDouble(Float.valueOf(3.14f)));
        assertEquals(Double.valueOf(-2.71828), Converter.convertToDouble(Double.valueOf(-2.71828)));

        // BigDecimal conversion
        assertEquals(Double.valueOf(123.456), Converter.convertToDouble(new java.math.BigDecimal("123.456")));

        // String conversions (numeric strings, with/without whitespace)
        assertEquals(Double.valueOf(99.99), Converter.convertToDouble("99.99"));
        assertEquals(Double.valueOf(10.0), Converter.convertToDouble(" 10 "));

        // Non‑numeric conversion should result in an exception (implementation throws IllegalArgumentException)
        try {
            Converter.convertToDouble(Boolean.TRUE);
            fail("Expected an exception when converting a non‑numeric type (Boolean) to Double");
        } catch (Exception ignored) {
            // Expected path – any exception type is acceptable for this test
        }
    }
}
