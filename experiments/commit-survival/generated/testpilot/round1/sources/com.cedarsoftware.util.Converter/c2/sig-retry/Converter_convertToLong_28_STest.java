package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_STest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Numeric types
        assertEquals(Long.valueOf(42L), Converter.convertToLong(Integer.valueOf(42)));
        assertEquals(Long.valueOf(123L), Converter.convertToLong(Long.valueOf(123L)));
        assertEquals(Long.valueOf(3L), Converter.convertToLong(Double.valueOf(3.14)));

        // String representations
        assertEquals(Long.valueOf(456L), Converter.convertToLong("456"));
        // Strings with surrounding whitespace are not accepted by Converter.convertToLong
        try {
            Converter.convertToLong("  789  ");
            fail("Expected IllegalArgumentException for whitespace‑padded string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Boolean values
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Invalid conversion should throw IllegalArgumentException
        try {
            Converter.convertToLong("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
