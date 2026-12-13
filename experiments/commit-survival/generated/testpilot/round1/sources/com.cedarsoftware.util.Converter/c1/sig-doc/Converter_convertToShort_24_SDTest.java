package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_SDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToShort(null));

        // Short input should be returned unchanged (value equality)
        Short original = 10;
        assertEquals("Short input should be unchanged", original, Converter.convertToShort(original));

        // Integer conversion
        Integer intVal = 123;
        assertEquals("Integer should be converted to Short", Short.valueOf((short) 123), Converter.convertToShort(intVal));

        // Long conversion
        Long longVal = 321L;
        assertEquals("Long should be converted to Short", Short.valueOf((short) 321), Converter.convertToShort(longVal));

        // Double conversion (fractional part is truncated)
        Double doubleVal = 12.9;
        assertEquals("Double should be converted to Short (truncated)", Short.valueOf((short) 12), Converter.convertToShort(doubleVal));

        // String numeric conversion
        String numericString = "55";
        assertEquals("Numeric String should be converted to Short", Short.valueOf((short) 55), Converter.convertToShort(numericString));

        // Invalid String conversion should throw an exception (NumberFormatException or similar)
        try {
            Converter.convertToShort("not-a-number");
            fail("Converting a non‑numeric String should throw an exception");
        } catch (Exception ignored) {
            // Expected path – any exception indicates the conversion failed as intended
        }
    }
}
