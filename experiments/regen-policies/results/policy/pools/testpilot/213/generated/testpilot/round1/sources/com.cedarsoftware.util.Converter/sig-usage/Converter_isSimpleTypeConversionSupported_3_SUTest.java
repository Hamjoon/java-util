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
        // throwing a NullPointerException.
        assertThat("null source should NOT be supported",
                Converter.isSimpleTypeConversionSupported(null, Integer.class),
                Matchers.is(false));

        assertThat("null target should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, null),
                Matchers.is(false));

        assertThat("both null should NOT be supported",
                Converter.isSimpleTypeConversionSupported(null, null),
                Matchers.is(false));
    }
}
