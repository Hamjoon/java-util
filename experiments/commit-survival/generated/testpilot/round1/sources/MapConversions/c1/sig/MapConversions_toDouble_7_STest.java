package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 */
public class MapConversions_toDouble_7_STest {

    @Test
    public void testToDouble() {
        // Create a mock Converter – the implementation of toDouble does not rely on it for the
        // primitive and simple object cases we are testing, but we provide a stub to satisfy the
        // method signature.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Double.class))).thenReturn(null);

        // 1. Null input should return null.
        assertNull("Null input must produce null", MapConversions.toDouble(null, mockConverter));

        // 2. Numeric wrapper types should be converted to their double value.
        assertEquals(Double.valueOf(42.0), MapConversions.toDouble(Integer.valueOf(42), mockConverter));
        assertEquals(Double.valueOf(3.14), MapConversions.toDouble(Double.valueOf(3.14), mockConverter));
        assertEquals(Double.valueOf(7.0), MapConversions.toDouble(Long.valueOf(7L), mockConverter));
        assertEquals(Double.valueOf(2.5), MapConversions.toDouble(Float.valueOf(2.5f), mockConverter));

        // 3. Numeric strings (including surrounding whitespace) should be parsed.
        assertEquals(Double.valueOf(123.45), MapConversions.toDouble("123.45", mockConverter));
        assertEquals(Double.valueOf(-10.0), MapConversions.toDouble(" -10 ", mockConverter));

        // 4. Boolean values – true maps to 1.0, false maps to 0.0 (the typical conversion rule).
        assertEquals(Double.valueOf(1.0), MapConversions.toDouble(Boolean.TRUE, mockConverter));
        assertEquals(Double.valueOf(0.0), MapConversions.toDouble(Boolean.FALSE, mockConverter));

        // 5. A non‑numeric string should cause a NumberFormatException.
        try {
            MapConversions.toDouble("not a number", mockConverter);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // Expected path – test passes.
        }
    }
}
