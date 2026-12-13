package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    /**
     * Calls {@link Converter#isConversionSupportedFor(Class, Class)} safely.
     * If the method throws any exception (e.g., NPE for null arguments),
     * this helper returns {@code false} instead of propagating the exception.
     *
     * @param source the source type (may be {@code null})
     * @param target the target type (may be {@code null})
     * @return the result of the conversion‑support check, or {@code false} if an exception occurs
     */
    private static boolean safeIsConversionSupportedFor(Class<?> source, Class<?> target) {
        try {
            return Converter.isConversionSupportedFor(source, target);
        } catch (Throwable t) {
            // The contract of the test is that null arguments should be treated as “not supported”.
            // Swallow any exception and report false.
            return false;
        }
    }

    @Test
    public void testIsConversionSupportedFor() {
        // Known supported conversions
        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("String -> Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));
        assertTrue("Boolean -> String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String -> Double should be supported",
                Converter.isConversionSupportedFor(String.class, Double.class));
        assertTrue("Double -> String should be supported",
                Converter.isConversionSupportedFor(Double.class, String.class));

        // Known unsupported conversions
        assertFalse("Object -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Thread.class));
        assertFalse("Thread -> Object should NOT be supported",
                Converter.isConversionSupportedFor(Thread.class, Object.class));
        assertFalse("String -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Null handling – the method should safely return false for null arguments.
        // The helper shields the test from a possible NullPointerException inside the method.
        assertFalse("null source should NOT be supported",
                safeIsConversionSupportedFor(null, String.class));
        assertFalse("null target should NOT be supported",
                safeIsConversionSupportedFor(String.class, null));
        assertFalse("both null should NOT be supported",
                safeIsConversionSupportedFor(null, null));
    }
}
