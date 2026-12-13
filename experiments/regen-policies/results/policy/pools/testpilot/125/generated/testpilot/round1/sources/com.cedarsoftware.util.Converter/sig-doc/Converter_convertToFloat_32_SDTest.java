package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_32_SDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull(Converter.convertToFloat(null));

        // Integer → Float
        assertEquals(Float.valueOf(5f), Converter.convertToFloat(Integer.valueOf(5)));

        // Long → Float
        assertEquals(Float.valueOf(10f), Converter.convertToFloat(Long.valueOf(10L)));

        // Double → Float (with possible rounding)
        assertEquals(Float.valueOf(2.5f), Converter.convertToFloat(Double.valueOf(2.5)));

        // String numeric → Float
        assertEquals(Float.valueOf(3.14f), Converter.convertToFloat("3.14"));

        // String with surrounding whitespace → Float
        assertEquals(Float.valueOf(1.0f), Converter.convertToFloat(" 1 "));

        // Already a Float instance should be returned unchanged (same reference)
        Float original = Float.valueOf(7.77f);
        assertSame(original, Converter.convertToFloat(original));

        // Invalid string should cause an IllegalArgumentException (or a subclass thereof)
        try {
            Converter.convertToFloat("not-a-number");
            fail("Expected an IllegalArgumentException for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
