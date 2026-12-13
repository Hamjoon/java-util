package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link Converter#isDirectConversionSupported(Class, Class)}.
 */
public class Converter_isDirectConversionSupported_3_STest {

    @Test
    public void testIsDirectConversionSupported() {
        // Same type – always supported
        assertTrue(Converter.isDirectConversionSupported(Integer.class, Integer.class));

        // Primitive ↔ wrapper conversions
        assertTrue(Converter.isDirectConversionSupported(int.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupported(Integer.class, int.class));

        // String ↔ primitive/wrapper conversions (parsing/formatting)
        assertTrue(Converter.isDirectConversionSupported(String.class, int.class));
        assertTrue(Converter.isDirectConversionSupported(int.class, String.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, Boolean.class));
        assertTrue(Converter.isDirectConversionSupported(Boolean.class, String.class));

        // Enum ↔ String conversion (common direct conversion)
        assertTrue(Converter.isDirectConversionSupported(String.class, java.math.RoundingMode.class));
        assertTrue(Converter.isDirectConversionSupported(java.math.RoundingMode.class, String.class));

        // Unsupported conversions – should return false
        assertFalse(Converter.isDirectConversionSupported(List.class, Integer.class));
        assertFalse(Converter.isDirectConversionSupported(ArrayList.class, String.class));
        assertFalse(Converter.isDirectConversionSupported(java.util.Date.class, String.class));
    }
}
