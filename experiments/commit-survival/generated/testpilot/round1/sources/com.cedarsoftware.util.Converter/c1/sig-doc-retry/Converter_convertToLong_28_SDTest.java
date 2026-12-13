package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_SDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Long input should be returned unchanged
        Long longVal = 123L;
        assertEquals(longVal, Converter.convertToLong(longVal));

        // Integer input should be converted to Long
        Integer intVal = 456;
        assertEquals(Long.valueOf(456L), Converter.convertToLong(intVal));

        // String containing a valid number should be parsed
        assertEquals(Long.valueOf(789L), Converter.convertToLong("789"));

        // Boolean true/false should map to 1L/0L
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Double input should be truncated to its long value
        Double doubleVal = 12.34;
        assertEquals(Long.valueOf(12L), Converter.convertToLong(doubleVal));

        // Invalid numeric string should throw IllegalArgumentException
        try {
            Converter.convertToLong("notANumber");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
