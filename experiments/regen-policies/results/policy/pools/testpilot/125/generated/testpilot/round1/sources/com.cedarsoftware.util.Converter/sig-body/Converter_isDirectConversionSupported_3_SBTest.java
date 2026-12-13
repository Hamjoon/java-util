package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_3_SBTest {

    @Test
    public void testIsDirectConversionSupported() {
        // Positive cases – conversions that are known to be directly supported by the default Converter
        assertTrue(Converter.isDirectConversionSupported(Integer.class, String.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupported(int.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupported(Integer.class, int.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, Date.class));
        assertTrue(Converter.isDirectConversionSupported(Date.class, String.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, Boolean.class));
        assertTrue(Converter.isDirectConversionSupported(Boolean.class, String.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, BigDecimal.class));
        assertTrue(Converter.isDirectConversionSupported(BigDecimal.class, String.class));

        // Negative cases – conversions that are NOT directly supported
        assertFalse(Converter.isDirectConversionSupported(String.class, ArrayList.class));
        assertFalse(Converter.isDirectConversionSupported(Integer.class, Date.class));
        assertFalse(Converter.isDirectConversionSupported(Date.class, Integer.class));
    }
}
