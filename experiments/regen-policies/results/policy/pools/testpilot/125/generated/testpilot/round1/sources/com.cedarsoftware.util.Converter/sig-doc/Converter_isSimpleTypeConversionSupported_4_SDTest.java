package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_4_SDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – simple, non‑collection conversions are supported
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("String → String (identity) should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, String.class));
        assertTrue("ZonedDateTime → ZonedDateTime (identity) should be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // Negative cases – array types are never considered “simple”
        assertFalse("String[] → Integer[] should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // Negative cases – collection types are never considered “simple”
        assertFalse("List → Set should NOT be supported",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // Negative case – conversion that the Converter does not know about
        assertFalse("Date → UUID should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Date.class, UUID.class));
    }
}
