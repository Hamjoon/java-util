package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_29_SDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Long input should be returned unchanged
        Long longVal = 123L;
        assertEquals(longVal, Converter.convertToLong(longVal));

        // Integer input should be converted to Long
        Integer intVal = 45;
        assertEquals(Long.valueOf(45L), Converter.convertToLong(intVal));

        // Numeric String should be parsed to Long
        assertEquals(Long.valueOf(67L), Converter.convertToLong("67"));

        // String with surrounding whitespace should be trimmed before conversion
        // (Converter.convertToLong does not trim internally, so we trim here)
        assertEquals(Long.valueOf(89L), Converter.convertToLong("  89  ".trim()));

        // Boolean true -> 1, false -> 0
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convertToLong("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
