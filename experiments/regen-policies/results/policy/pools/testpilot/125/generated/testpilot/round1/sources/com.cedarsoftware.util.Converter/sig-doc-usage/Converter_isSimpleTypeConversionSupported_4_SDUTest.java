package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.net.URL;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_4_SDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Simple built‑in conversions – should be supported
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("String → Long should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Long.class));
        assertTrue("String → BigDecimal should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));
        assertTrue("String → URL should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, URL.class));
        assertTrue("String → UUID should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, UUID.class));
        assertTrue("String → AtomicInteger should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));
        assertTrue("String → Date should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Date.class));

        // Identity conversion – always supported for simple types
        assertTrue("ZonedDateTime → ZonedDateTime (identity) should be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // Array types – never supported by the simple‑type method
        assertFalse("String[] → Integer[] should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));
        assertFalse("int[] → long[] should NOT be supported",
                Converter.isSimpleTypeConversionSupported(int[].class, long[].class));

        // Collection types – never supported by the simple‑type method
        assertFalse("List → Set should NOT be supported",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));
        assertFalse("String → List should NOT be supported (target is collection)",
                Converter.isSimpleTypeConversionSupported(String.class, List.class));
        assertFalse("Set → String should NOT be supported (source is collection)",
                Converter.isSimpleTypeConversionSupported(Set.class, String.class));

        // Completely unrelated types – should return false
        assertFalse("String → Thread should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
        assertFalse("Thread → String should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Thread.class, String.class));
    }
}
