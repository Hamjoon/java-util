package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_32_SBDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Integer to Float
        assertEquals(Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Long to Float
        assertEquals(Float.valueOf(123f), Converter.convertToFloat(Long.valueOf(123L)));

        // Double to Float (note possible rounding)
        assertEquals(Float.valueOf(5.5f), Converter.convertToFloat(Double.valueOf(5.5)));

        // String containing a numeric value
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat("3.14"));

        // String with surrounding whitespace
        assertEquals(Float.valueOf(2.71f), Converter.convertToFloat(" 2.71 "));

        // Invalid numeric string should result in an exception (IllegalArgumentException or NumberFormatException)
        try {
            Converter.convertToFloat("not a number");
            fail("Expected an exception when converting a non‑numeric string to Float");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
