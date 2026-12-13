package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convertToShort(Object)}.
 */
public class Converter_convertToShort_25_STest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Direct Short instance
        Short s = 42;
        assertSame(s, Converter.convertToShort(s));

        // Numeric types
        assertEquals(Short.valueOf((short) 7), Converter.convertToShort(Byte.valueOf((byte) 7)));
        assertEquals(Short.valueOf((short) 12345), Converter.convertToShort(Integer.valueOf(12345)));
        assertEquals(Short.valueOf((short) -30000), Converter.convertToShort(Long.valueOf(-30000L)));
        assertEquals(Short.valueOf((short) 12), Converter.convertToShort(Float.valueOf(12.9f)));
        assertEquals(Short.valueOf((short) -9), Converter.convertToShort(Double.valueOf(-9.1)));
        assertEquals(Short.valueOf((short) 55), Converter.convertToShort(new BigDecimal("55")));

        // String representations
        assertEquals(Short.valueOf((short) 256), Converter.convertToShort("256"));
        assertEquals(Short.valueOf((short) -128), Converter.convertToShort("-128"));

        // Boolean values
        assertEquals(Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals(Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));

        // Invalid string should cause a NumberFormatException
        try {
            Converter.convertToShort("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }

        // An object that cannot be converted should also cause an exception
        try {
            Converter.convertToShort(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
