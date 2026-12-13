package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull(Converter.convertToDouble(null));

        // Numeric wrapper types
        assertEquals(Double.valueOf(42.0), Converter.convertToDouble(Integer.valueOf(42)));
        assertEquals(Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));
        assertEquals(Double.valueOf(3.14f), Converter.convertToDouble(Float.valueOf(3.14f)));
        assertEquals(Double.valueOf(-2.71828), Converter.convertToDouble(Double.valueOf(-2.71828)));

        // String representations of numbers
        assertEquals(Double.valueOf(99.99), Converter.convertToDouble("99.99"));
        assertEquals(Double.valueOf(10.0), Converter.convertToDouble(" 10 "));

        // Invalid string should result in an exception (implementation throws IllegalArgumentException or NumberFormatException)
        try {
            Converter.convertToDouble("not a number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
