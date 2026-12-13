package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_SBDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToShort(null));

        // Direct Short instance
        Short fromShort = 123;
        assertEquals("Short instance should be returned unchanged", fromShort, Converter.convertToShort(fromShort));

        // Integer to Short
        Integer fromInt = 456;
        assertEquals("Integer should be converted to Short", Short.valueOf((short) 456), Converter.convertToShort(fromInt));

        // Long to Short (including negative value)
        Long fromLong = -200L;
        assertEquals("Long should be converted to Short", Short.valueOf((short) -200), Converter.convertToShort(fromLong));

        // String numeric (plain and with surrounding whitespace)
        assertEquals("String numeric should be parsed to Short", Short.valueOf((short) 78), Converter.convertToShort("78"));
        assertEquals("String with whitespace should be parsed to Short", Short.valueOf((short) 9), Converter.convertToShort(" 9 "));

        // Boolean conversion (true → 1, false → 0)
        assertEquals("Boolean true should become Short 1", Short.valueOf((short) 1), Converter.convertToShort(Boolean.TRUE));
        assertEquals("Boolean false should become Short 0", Short.valueOf((short) 0), Converter.convertToShort(Boolean.FALSE));

        // Double conversion (fractional part is truncated)
        Double fromDouble = 12.34;
        assertEquals("Double should be converted to Short by truncation", Short.valueOf((short) 12), Converter.convertToShort(fromDouble));

        // Out‑of‑range conversion should result in an exception (implementation throws an exception for overflow)
        try {
            Converter.convertToShort(Integer.valueOf(40_000)); // exceeds Short.MAX_VALUE
            fail("Expected an exception when converting a value outside the Short range");
        } catch (Exception ignored) {
            // Expected path – any exception type is acceptable for this test
        }
    }
}
