package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_3_SBDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // -----------------------------------------------------------------
        // Positive cases – simple, non‑collection conversions that are known
        // to be supported by the library.
        // -----------------------------------------------------------------
        // String → Integer (built‑in numeric conversion)
        assertTrue("String should be convertible to Integer",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // ZonedDateTime → ZonedDateTime (identity conversion)
        assertTrue("Identity conversion for ZonedDateTime must be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // -----------------------------------------------------------------
        // Negative cases – array or collection types must always return false.
        // -----------------------------------------------------------------
        // Array conversion (always false)
        assertFalse("Array types must not be considered simple conversions",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection conversion (always false)
        assertFalse("Collection types must not be considered simple conversions",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // -----------------------------------------------------------------
        // Unsupported simple type conversion – source and target are simple
        // types but no conversion rule exists.
        // -----------------------------------------------------------------
        // String → Thread (no conversion rule)
        assertFalse("String should not be convertible to Thread",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
    }
}
