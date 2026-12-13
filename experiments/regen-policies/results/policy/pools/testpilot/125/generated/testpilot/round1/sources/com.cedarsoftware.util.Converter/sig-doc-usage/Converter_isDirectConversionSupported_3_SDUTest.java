package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_3_SDUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // -----------------------------------------------------------------
        // 1. Simple direct conversions that are known to be supported
        // -----------------------------------------------------------------
        // String → Integer (built‑in numeric conversion)
        assertTrue("String → Integer should be directly supported",
                Converter.isDirectConversionSupported(String.class, Integer.class));

        // Integer → String (built‑in toString conversion)
        assertTrue("Integer → String should be directly supported",
                Converter.isDirectConversionSupported(Integer.class, String.class));

        // String → Long (built‑in numeric conversion)
        assertTrue("String → Long should be directly supported",
                Converter.isDirectConversionSupported(String.class, Long.class));

        // -----------------------------------------------------------------
        // 2. Simple direct conversions that are NOT supported
        // -----------------------------------------------------------------
        // String → Thread (no conversion rule)
        assertFalse("String → Thread should NOT be directly supported",
                Converter.isDirectConversionSupported(String.class, Thread.class));

        // Integer → java.util.Date (no conversion rule)
        assertFalse("Integer → Date should NOT be directly supported",
                Converter.isDirectConversionSupported(Integer.class, java.util.Date.class));

        // -----------------------------------------------------------------
        // 3. Array‑to‑array direct conversion where component conversion IS supported
        // -----------------------------------------------------------------
        // String[] → Integer[] : array conversion + component conversion (String→Integer)
        assertTrue("String[] → Integer[] should be directly supported (array + component)",
                Converter.isDirectConversionSupported(String[].class, Integer[].class));

        // Integer[] → String[] : array conversion + component conversion (Integer→String)
        assertTrue("Integer[] → String[] should be directly supported (array + component)",
                Converter.isDirectConversionSupported(Integer[].class, String[].class));

        // -----------------------------------------------------------------
        // 4. Array‑to‑array direct conversion where component conversion is NOT supported
        // -----------------------------------------------------------------
        // String[] → Thread[] : array conversion is possible but component conversion (String→Thread) is not
        assertFalse("String[] → Thread[] should NOT be directly supported (component unsupported)",
                Converter.isDirectConversionSupported(String[].class, Thread[].class));

        // -----------------------------------------------------------------
        // 5. Mismatched array / non‑array types – should be false
        // -----------------------------------------------------------------
        // String[] → Integer (different kind)
        assertFalse("String[] → Integer should NOT be directly supported (array vs non‑array)",
                Converter.isDirectConversionSupported(String[].class, Integer.class));

        // Integer → String[] (different kind)
        assertFalse("Integer → String[] should NOT be directly supported (non‑array vs array)",
                Converter.isDirectConversionSupported(Integer.class, String[].class));
    }
}
