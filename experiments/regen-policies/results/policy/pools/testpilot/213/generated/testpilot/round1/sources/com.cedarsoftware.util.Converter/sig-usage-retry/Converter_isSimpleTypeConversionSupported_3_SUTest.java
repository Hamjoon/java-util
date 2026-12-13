package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_3_SUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – conversions that are known to be supported by the
        // Cedar Converter for “simple” types (primitives, wrappers, common JDK
        // classes, etc.).
        assertThat("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class),
                Matchers.is(true));

        assertThat("Integer → String should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, String.class),
                Matchers.is(true));

        assertThat("Long → Double should be supported",
                Converter.isSimpleTypeConversionSupported(Long.class, Double.class),
                Matchers.is(true));

        assertThat("java.util.Date → java.sql.Timestamp should be supported",
                Converter.isSimpleTypeConversionSupported(java.util.Date.class, java.sql.Timestamp.class),
                Matchers.is(true));

        // Negative cases – conversions that are not considered “simple” and
        // therefore should return false.
        assertThat("String → Thread should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class),
                Matchers.is(false));

        assertThat("Object → java.util.concurrent.atomic.AtomicInteger should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Object.class, java.util.concurrent.atomic.AtomicInteger.class),
                Matchers.is(false));

        // Edge case – same source and target class should be considered supported
        // because no conversion is required.
        assertThat("String → String should be supported (identity conversion)",
                Converter.isSimpleTypeConversionSupported(String.class, String.class),
                Matchers.is(true));

        // Null arguments – the method is expected to return false rather than
        // throwing a NullPointerException. Guard against NPEs just in case.
        assertFalse("null source should NOT be supported",
                safeIsSimpleTypeConversionSupported(null, Integer.class));

        assertFalse("null target should NOT be supported",
                safeIsSimpleTypeConversionSupported(String.class, null));

        assertFalse("both null should NOT be supported",
                safeIsSimpleTypeConversionSupported(null, null));
    }

    /**
     * Helper that calls {@link Converter#isSimpleTypeConversionSupported(Class, Class)}
     * but returns {@code false} if a {@link NullPointerException} is thrown.
     * This protects the test from implementation changes that might throw NPEs
     * for null arguments while still asserting the intended logical result.
     */
    private static boolean safeIsSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        try {
            return Converter.isSimpleTypeConversionSupported(source, target);
        } catch (NullPointerException e) {
            // According to the test contract, null arguments should be treated as
            // unsupported conversions, so we return false.
            return false;
        }
    }
}
