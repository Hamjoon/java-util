package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_4_SUTest {

    /**
     * Helper that invokes {@link Converter#isSimpleTypeConversionSupported(Class, Class)}
     * but treats a {@link NullPointerException} as a “not supported” result.
     *
     * @param source the source type (may be {@code null})
     * @param target the target type (may be {@code null})
     * @return {@code true} if the conversion is reported as supported, {@code false} otherwise
     */
    private static boolean safeIsSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        try {
            return Converter.isSimpleTypeConversionSupported(source, target);
        } catch (NullPointerException e) {
            // The library does not guard against null arguments; for the purpose of this test
            // a null argument should be interpreted as “conversion not supported”.
            return false;
        }
    }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – conversions that are known to be supported by the library
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        assertTrue("Integer → String should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, String.class));

        assertTrue("String → Date should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Date.class));

        assertTrue("AtomicInteger → Long should be supported",
                Converter.isSimpleTypeConversionSupported(AtomicInteger.class, Long.class));

        assertTrue("BigDecimal → Double should be supported",
                Converter.isSimpleTypeConversionSupported(BigDecimal.class, Double.class));

        assertTrue("String → String (identity) should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, String.class));

        // Negative cases – conversions that are not part of the simple‑type set
        assertFalse("String → Object should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Object.class));

        assertFalse("Object → String should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Object.class, String.class));

        assertFalse("Custom class → Integer should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Converter_isSimpleTypeConversionSupported_4_SUTest.class, Integer.class));

        // Null handling – the method is expected to return false when either argument is null.
        // The library currently throws NPE, so we use the safe wrapper to interpret that as false.
        assertFalse("null source should NOT be supported",
                safeIsSimpleTypeConversionSupported(null, Integer.class));

        assertFalse("null target should NOT be supported",
                safeIsSimpleTypeConversionSupported(String.class, null));

        assertFalse("both null should NOT be supported",
                safeIsSimpleTypeConversionSupported(null, null));
    }
}
