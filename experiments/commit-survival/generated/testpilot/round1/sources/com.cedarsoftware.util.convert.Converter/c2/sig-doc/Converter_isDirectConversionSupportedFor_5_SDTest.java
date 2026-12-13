package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_SDTest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        Converter converter = new Converter();

        // Direct conversion between common types should be reported as supported
        assertTrue("String → Integer should be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer → String should be a direct conversion",
                converter.isDirectConversionSupportedFor(Integer.class, String.class));

        // Same‑type conversion is always supported (no actual conversion needed)
        assertTrue("String → String should be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, String.class));

        // Types for which no direct converter is registered must return false
        assertFalse("String → Date should NOT be a direct conversion",
                converter.isDirectConversionSupportedFor(String.class, Date.class));
    }
}
