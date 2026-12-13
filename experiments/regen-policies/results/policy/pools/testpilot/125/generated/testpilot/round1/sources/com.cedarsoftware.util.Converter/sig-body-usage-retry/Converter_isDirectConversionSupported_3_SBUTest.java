package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Converter#isDirectConversionSupported(Class, Class)}.
 * The test verifies that known direct conversions return {@code true}
 * and that conversions which are not directly supported (including
 * inheritance‑based or unrelated type conversions) return {@code false}.
 */
public class Converter_isDirectConversionSupported_3_SBUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // Direct conversion should be reported as supported:
        // 1. Identity conversion (same source and target)
        assertTrue("Identity conversion should be direct",
                Converter.isDirectConversionSupported(String.class, String.class));

        // 2. Known built‑in direct conversion: String ↔ Integer
        assertTrue("String → Integer should be direct",
                Converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be direct",
                Converter.isDirectConversionSupported(Integer.class, String.class));

        // 3. Numeric widening (e.g., Integer → Long) is also considered a direct conversion
        //    by the current implementation of Converter, so we expect true here.
        assertTrue("Integer → Long should be direct",
                Converter.isDirectConversionSupported(Integer.class, Long.class));

        // 4. Unrelated types such as String → java.util.Date are not direct
        assertFalse("String → Date should NOT be direct",
                Converter.isDirectConversionSupported(String.class, Date.class));
    }
}
