package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // Use a real Converter instance – the implementation of toDouble does not rely on any
        // custom conversion rules for the primitive and simple object cases we are testing.
        Converter converter = new Converter();

        // 1. Null input should return null.
        assertNull("Null input must produce null", MapConversions.toDouble(null, converter));

        // 2. Numeric wrapper types should be converted to their double value.
        assertEquals(Double.valueOf(42.0), MapConversions.toDouble(Integer.valueOf(42), converter));
        assertEquals(Double.valueOf(3.14), MapConversions.toDouble(Double.valueOf(3.14), converter));
        assertEquals(Double.valueOf(7.0), MapConversions.toDouble(Long.valueOf(7L), converter));
        assertEquals(Double.valueOf(2.5), MapConversions.toDouble(Float.valueOf(2.5f), converter));

        // 3. Numeric strings (including surrounding whitespace) should be parsed.
        assertEquals(Double.valueOf(123.45), MapConversions.toDouble("123.45", converter));
        assertEquals(Double.valueOf(-10.0), MapConversions.toDouble(" -10 ", converter));

        // 4. Boolean values – true maps to 1.0, false maps to 0.0 (the typical conversion rule).
        assertEquals(Double.valueOf(1.0), MapConversions.toDouble(Boolean.TRUE, converter));
        assertEquals(Double.valueOf(0.0), MapConversions.toDouble(Boolean.FALSE, converter));

        // 5. A non‑numeric string should cause a NumberFormatException.
        try {
            MapConversions.toDouble("not a number", converter);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // Expected path – test passes.
        }
    }
}
