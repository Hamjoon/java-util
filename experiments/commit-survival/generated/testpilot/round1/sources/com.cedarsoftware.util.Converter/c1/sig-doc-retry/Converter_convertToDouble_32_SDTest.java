package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convertToDouble_32_SDTest {

    @Test
    public void testConvertToDouble() {
        // null input should return null
        assertNull(Converter.convertToDouble(null));

        // Numbers should be converted to their double representation
        assertEquals(Double.valueOf(5.0), Converter.convertToDouble(Integer.valueOf(5)));
        assertEquals(Double.valueOf(1234567890123L), Converter.convertToDouble(Long.valueOf(1234567890123L)));
        // Float values are converted preserving the exact float precision, so use a delta
        assertEquals(3.14, Converter.convertToDouble(Float.valueOf(3.14f)), 1e-6);
        assertEquals(Double.valueOf(2.718), Converter.convertToDouble(Double.valueOf(2.718)));

        // Strings that represent numbers should be parsed
        assertEquals(Double.valueOf(42.5), Converter.convertToDouble("42.5"));
        assertEquals(Double.valueOf(7.0), Converter.convertToDouble("  7  "));

        // Non‑numeric strings should cause an IllegalArgumentException
        try {
            Converter.convertToDouble("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
