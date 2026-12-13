package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_4_SBDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Simple built‑in conversion (String → Integer) should be supported
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // Identity conversion for a simple type (ZonedDateTime → ZonedDateTime) should be supported
        assertTrue("ZonedDateTime → ZonedDateTime should be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // Array types are never considered “simple” – should return false
        assertFalse("String[] → Integer[] should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection types are never considered “simple” – should return false
        assertFalse("List → Set should NOT be supported",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // Conversion between unrelated non‑simple types should be false
        assertFalse("String → Thread should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
    }
}
