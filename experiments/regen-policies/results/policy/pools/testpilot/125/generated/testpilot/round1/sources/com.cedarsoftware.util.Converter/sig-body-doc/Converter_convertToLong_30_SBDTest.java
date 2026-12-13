package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_30_SBDTest {

    @Test
    public void testConvertToLong() {
        // null should return null
        assertNull(Converter.convertToLong(null));

        // Long instance should be returned unchanged (same reference)
        Long originalLong = 123L;
        assertSame(originalLong, Converter.convertToLong(originalLong));

        // Integer should be converted to Long with same numeric value
        assertEquals(Long.valueOf(42L), Converter.convertToLong(Integer.valueOf(42)));

        // String containing a valid number should be parsed to Long
        assertEquals(Long.valueOf(-7L), Converter.convertToLong("-7"));

        // Boolean true/false should be converted to 1/0 respectively (common conversion rule)
        assertEquals(Long.valueOf(1L), Converter.convertToLong(Boolean.TRUE));
        assertEquals(Long.valueOf(0L), Converter.convertToLong(Boolean.FALSE));

        // Invalid numeric string should cause a conversion exception
        try {
            Converter.convertToLong("not a number");
            fail("Expected an exception when converting a non‑numeric string to Long");
        } catch (Exception ignored) {
            // Expected path – any exception type indicates conversion failure
        }
    }
}
