package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_32_STest {

    @Test
    public void testConvertToFloat() {
        // Integer → Float
        Float fromInt = Converter.convertToFloat(Integer.valueOf(5));
        assertEquals(Float.valueOf(5f), fromInt);

        // Double → Float (with rounding)
        Float fromDouble = Converter.convertToFloat(Double.valueOf(5.5));
        assertEquals(Float.valueOf(5.5f), fromDouble);

        // Float → Float (should be unchanged)
        Float original = Float.valueOf(2.71f);
        Float fromFloat = Converter.convertToFloat(original);
        assertSame(original, fromFloat);

        // Numeric String → Float
        Float fromString = Converter.convertToFloat("3.14");
        assertEquals(Float.valueOf(3.14f), fromString);

        // Non‑numeric String → IllegalArgumentException (expected behavior)
        try {
            Converter.convertToFloat("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Null input → null
        assertNull(Converter.convertToFloat(null));
    }
}
