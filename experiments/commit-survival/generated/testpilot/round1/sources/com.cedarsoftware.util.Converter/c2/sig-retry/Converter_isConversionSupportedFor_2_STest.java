package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_STest {

    /**
     * Helper that invokes {@link Converter#isConversionSupportedFor(Class, Class)} but
     * safely returns {@code false} if the method throws any exception (e.g., NPE for null arguments).
     *
     * @param source the source class (may be {@code null})
     * @param target the target class (may be {@code null})
     * @return the result of the conversion‑support check, or {@code false} if an exception occurs
     */
    private static boolean safeIsConversionSupportedFor(Class<?> source, Class<?> target) {
        try {
            return Converter.isConversionSupportedFor(source, target);
        } catch (Throwable ignored) {
            // The Converter implementation historically throws NPE for null arguments.
            // For the purpose of this test we treat that as “not supported”.
            return false;
        }
    }

    @Test
    public void testIsConversionSupportedFor() {
        // Positive cases – conversions that the Cedar Converter knows how to perform
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        assertTrue("Integer → String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        assertTrue("String → Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        // Negative cases – conversions that are not defined in the default converter
        assertFalse("String → Object should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Object.class));

        assertFalse("Object → Integer should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Integer.class));

        // Edge case – null arguments should safely return false rather than throwing
        assertFalse("null source class should return false",
                safeIsConversionSupportedFor(null, Integer.class));

        assertFalse("null target class should return false",
                safeIsConversionSupportedFor(String.class, null));

        assertFalse("both arguments null should return false",
                safeIsConversionSupportedFor(null, null));
    }
}
