package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.ZonedDateTime;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Date;
import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.net.URL;
import java.util.UUID;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_3_SDUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive simple conversions (built‑in JDK simple types)
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Date.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, BigDecimal.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, AtomicInteger.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, URL.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, UUID.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, LocalDate.class));

        // Identity conversion – should be considered a simple type conversion
        assertTrue(Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // Array types – always false for simple‑type conversion
        assertFalse(Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Collection types – always false for simple‑type conversion
        assertFalse(Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // Unsupported conversion – should return false
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
    }
}
