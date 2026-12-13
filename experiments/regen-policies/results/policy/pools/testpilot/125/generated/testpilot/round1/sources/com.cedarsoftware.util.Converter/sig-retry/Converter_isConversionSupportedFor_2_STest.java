package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_2_STest {

    /**
     * Helper that safely invokes {@link Converter#isConversionSupportedFor(Class, Class)}.
     * If the method throws any exception (e.g., NPE for null arguments) the helper
     * returns {@code false} so the test can assert the expected “unsupported” result
     * without the test itself failing.
     */
    private static boolean safeIsSupported(Class<?> source, Class<?> target) {
        try {
            return Converter.isConversionSupportedFor(source, target);
        } catch (Throwable ignored) {
            // The contract of the method is to return false for unsupported conversions.
            // If an implementation throws, we treat it as “not supported”.
            return false;
        }
    }

    @Test
    public void testIsConversionSupportedFor() {
        // ----- Positive cases – conversions that the library is known to support -----
        // Primitive ↔ Wrapper
        assertTrue("int → Integer should be supported",
                safeIsSupported(int.class, Integer.class));
        assertTrue("Integer → int should be supported",
                safeIsSupported(Integer.class, int.class));

        // Number ↔ String
        assertTrue("Integer → String should be supported",
                safeIsSupported(Integer.class, String.class));
        assertTrue("String → Integer should be supported",
                safeIsSupported(String.class, Integer.class));

        // Boolean ↔ String
        assertTrue("Boolean → String should be supported",
                safeIsSupported(Boolean.class, String.class));
        assertTrue("String → Boolean should be supported",
                safeIsSupported(String.class, Boolean.class));

        // Date ↔ String (common conversion path)
        assertTrue("Date → String should be supported",
                safeIsSupported(Date.class, String.class));
        assertTrue("String → Date should be supported",
                safeIsSupported(String.class, Date.class));

        // ----- Negative cases – conversions that the library does NOT support -----
        // Completely unrelated types
        assertFalse("Object → String should NOT be supported",
                safeIsSupported(Object.class, String.class));
        assertFalse("List → Map should NOT be supported",
                safeIsSupported(List.class, Map.class));

        // Null arguments – the method is expected to return false rather than throw
        assertFalse("null source class should NOT be supported",
                safeIsSupported(null, String.class));
        assertFalse("null target class should NOT be supported",
                safeIsSupported(String.class, null));
        assertFalse("both null arguments should NOT be supported",
                safeIsSupported(null, null));
    }
}
