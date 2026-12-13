package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_SBTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Integer to Float conversion
        assertEquals(Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Double to Float conversion (allowing small rounding differences)
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat(Double.valueOf(3.14)));

        // String numeric to Float conversion
        assertEquals(Float.valueOf(2.71f), Converter.convertToFloat("2.71"));

        // Invalid String should cause a conversion exception (any RuntimeException is acceptable)
        try {
            Converter.convertToFloat("not a number");
            fail("Expected an exception when converting a non‑numeric string to Float");
        } catch (Exception ignored) {
            // Expected path – the converter should reject non‑numeric strings
        }
    }
}
