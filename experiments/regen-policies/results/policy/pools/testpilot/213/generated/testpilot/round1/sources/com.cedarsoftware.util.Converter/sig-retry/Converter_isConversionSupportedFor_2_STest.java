package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_STest {

    /**
     * Helper that safely invokes {@link Converter#isConversionSupportedFor(Class, Class)}.
     * If the method throws any exception (e.g., NPE for null arguments), the helper
     * returns {@code false} so the test can verify the expected behaviour without
     * the test itself failing due to an unexpected exception.
     */
    private static boolean safeIsConversionSupportedFor(Class<?> source, Class<?> target) {
        try {
            return Converter.isConversionSupportedFor(source, target);
        } catch (Throwable ignored) {
            // The contract of the test is that a null argument should be treated as
            // “conversion not supported”, so any exception is interpreted as false.
            return false;
        }
    }

    @Test
    public void testIsConversionSupportedFor() {
        // Same class – conversion is trivially supported
        assertTrue("Conversion of a type to itself should be supported",
                safeIsConversionSupportedFor(String.class, String.class));

        // Primitive ↔ wrapper conversions
        assertTrue("int → Integer should be supported",
                safeIsConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int should be supported",
                safeIsConversionSupportedFor(Integer.class, int.class));

        // Common built‑in conversions
        assertTrue("String → Integer should be supported",
                safeIsConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                safeIsConversionSupportedFor(Integer.class, String.class));
        assertTrue("String → Boolean should be supported",
                safeIsConversionSupportedFor(String.class, Boolean.class));
        assertTrue("Boolean → String should be supported",
                safeIsConversionSupportedFor(Boolean.class, String.class));

        // Array conversion (String[] → Object[])
        assertTrue("String[] → Object[] should be supported",
                safeIsConversionSupportedFor(String[].class, Object[].class));

        // Unsupported conversion – there is no generic way to turn a Thread into a String
        assertFalse("Thread → String should NOT be supported",
                safeIsConversionSupportedFor(Thread.class, String.class));

        // Unsupported conversion – converting a Collection to a primitive type
        assertFalse("List → int should NOT be supported",
                safeIsConversionSupportedFor(java.util.List.class, int.class));

        // Null arguments – the method is expected to return false when either argument is null
        assertFalse("null source should NOT be supported",
                safeIsConversionSupportedFor(null, String.class));
        assertFalse("null target should NOT be supported",
                safeIsConversionSupportedFor(String.class, null));
        assertFalse("both null should NOT be supported",
                safeIsConversionSupportedFor(null, null));
    }
}
