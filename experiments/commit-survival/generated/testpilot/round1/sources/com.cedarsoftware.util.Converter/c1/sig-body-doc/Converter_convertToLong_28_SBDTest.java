package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_SBDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull(Converter.convertToLong(null));

        // Direct Long instance
        Long expected = 123L;
        assertEquals(expected, Converter.convertToLong(expected));

        // Integer should be converted to Long
        assertEquals(expected, Converter.convertToLong(Integer.valueOf(123)));

        // String containing a valid number
        assertEquals(expected, Converter.convertToLong("123"));

        // Boolean values (true -> 1, false -> 0)
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // BigDecimal should be converted correctly
        assertEquals(expected, Converter.convertToLong(new java.math.BigDecimal("123")));

        // Invalid numeric string should cause an IllegalArgumentException
        try {
            Converter.convertToLong("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }
}
