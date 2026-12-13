package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_SBDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToFloat(null));

        // Integer input should be converted to Float preserving the numeric value
        assertEquals("Integer 5 should become Float 5.0f",
                Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Double input should be converted to Float with appropriate rounding/truncation
        assertEquals("Double 5.5 should become Float 5.5f",
                Float.valueOf(5.5f), Converter.convertToFloat(Double.valueOf(5.5)));

        // String containing a valid floating‑point number should be parsed correctly
        assertEquals("String \"3.14\" should become Float 3.14f",
                Float.valueOf(3.14f), Converter.convertToFloat("3.14"));

        // String with surrounding whitespace should be trimmed and parsed
        assertEquals("String \" 2 \" should become Float 2.0f",
                Float.valueOf(2.0f), Converter.convertToFloat(" 2 "));

        // An invalid numeric string should cause a conversion exception (any RuntimeException is acceptable)
        try {
            Converter.convertToFloat("abc");
            fail("Converting a non‑numeric string should throw an exception");
        } catch (Exception ignored) {
            // Expected path – the exact exception type is implementation dependent
        }
    }
}
