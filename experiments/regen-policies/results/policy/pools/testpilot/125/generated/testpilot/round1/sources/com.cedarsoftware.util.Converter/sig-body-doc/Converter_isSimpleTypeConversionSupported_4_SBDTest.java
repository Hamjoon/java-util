package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Set;
import java.time.ZonedDateTime;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_4_SBDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // -----------------------------------------------------------------
        // Positive cases – simple, non‑collection conversions that are known
        // to be supported by the Cedar Converter.
        // -----------------------------------------------------------------
        // String → Integer (numeric parsing)
        assertTrue("String should be convertible to Integer",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // ZonedDateTime → ZonedDateTime (identity conversion)
        assertTrue("ZonedDateTime should be convertible to itself",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // -----------------------------------------------------------------
        // Negative cases – any array or collection involvement must return false
        // -----------------------------------------------------------------
        // Array to array conversion is explicitly excluded
        assertFalse("String[] → Integer[] must be reported as unsupported",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection to collection conversion is also excluded
        assertFalse("List → Set must be reported as unsupported",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // -----------------------------------------------------------------
        // Negative case – a conversion that the library does not know how to
        // perform (e.g., String → java.util.concurrent.atomic.AtomicInteger)
        // -----------------------------------------------------------------
        assertFalse("String → AtomicInteger should be unsupported",
                Converter.isSimpleTypeConversionSupported(String.class,
                        java.util.concurrent.atomic.AtomicInteger.class));
    }
}
