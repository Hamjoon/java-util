package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.DayOfWeek;
import java.util.Date;

public class Converter_isDirectConversionSupported_3_SDTest {

    @Test
    public void testIsDirectConversionSupported() {
        // -----------------------------------------------------------------
        // 1. Simple direct conversions that the library knows about
        // -----------------------------------------------------------------
        // String → Integer (numeric parsing) – should be supported
        assertTrue("String → Integer should be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Integer.class));

        // Integer → String – should be supported
        assertTrue("Integer → String should be a direct conversion",
                Converter.isDirectConversionSupported(Integer.class, String.class));

        // -----------------------------------------------------------------
        // 2. Conversions that are NOT directly supported
        // -----------------------------------------------------------------
        // Date → Integer – no built‑in direct conversion
        assertFalse("Date → Integer should NOT be a direct conversion",
                Converter.isDirectConversionSupported(Date.class, Integer.class));

        // String → DayOfWeek (enum) – enum conversion is handled via collection/enum set logic,
        // not as a simple direct conversion
        assertFalse("String → Enum should NOT be a direct conversion",
                Converter.isDirectConversionSupported(String.class, DayOfWeek.class));

        // -----------------------------------------------------------------
        // 3. Array‑to‑array conversions where component types are supported
        // -----------------------------------------------------------------
        // String[] → Integer[] – array conversion is supported *and* component conversion is supported
        assertTrue("String[] → Integer[] should be a direct conversion (array + component)",
                Converter.isDirectConversionSupported(String[].class, Integer[].class));

        // Integer[] → String[] – reverse direction also supported
        assertTrue("Integer[] → String[] should be a direct conversion (array + component)",
                Converter.isDirectConversionSupported(Integer[].class, String[].class));

        // -----------------------------------------------------------------
        // 4. Array‑to‑array conversions where component types are NOT supported
        // -----------------------------------------------------------------
        // Date[] → Integer[] – array conversion is possible but component conversion is not
        assertFalse("Date[] → Integer[] should NOT be a direct conversion (component unsupported)",
                Converter.isDirectConversionSupported(Date[].class, Integer[].class));

        // -----------------------------------------------------------------
        // 5. Mismatched array / non‑array conversions – should be false
        // -----------------------------------------------------------------
        // Non‑array source to array target
        assertFalse("String → Integer[] should NOT be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Integer[].class));

        // Array source to non‑array target
        assertFalse("String[] → Integer should NOT be a direct conversion",
                Converter.isDirectConversionSupported(String[].class, Integer.class));
    }
}
