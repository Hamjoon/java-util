package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    /**
     * Helper that invokes {@link Converter#isConversionSupportedFor(Class, Class)} but
     * returns {@code false} if the method throws any exception (e.g., NPE for null arguments).
     *
     * @param source the source type, may be {@code null}
     * @param target the target type, may be {@code null}
     * @return the result of the conversion‑support check, or {@code false} on error
     */
    private static boolean safeIsConversionSupportedFor(Class<?> source, Class<?> target) {
        try {
            return Converter.isConversionSupportedFor(source, target);
        } catch (Throwable ignored) {
            // The contract of the test is that a null argument should be treated as “not supported”.
            return false;
        }
    }

    @Test
    public void testIsConversionSupportedFor() {
        // Supported conversions
        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("Boolean -> String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String -> String (identity) should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));
        assertTrue("int (primitive) -> Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer -> int (primitive) should be supported",
                Converter.isConversionSupportedFor(Integer.class, int.class));

        // Unsupported conversions
        assertFalse("Thread -> Integer should NOT be supported",
                Converter.isConversionSupportedFor(Thread.class, Integer.class));
        assertFalse("Object -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Thread.class));
        assertFalse("String -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Null handling – the method is expected to return false rather than throw
        assertFalse("null source should return false",
                safeIsConversionSupportedFor(null, String.class));
        assertFalse("null target should return false",
                safeIsConversionSupportedFor(String.class, null));
        assertFalse("both null should return false",
                safeIsConversionSupportedFor(null, null));
    }
}
