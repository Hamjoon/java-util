package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link Converter#isDirectConversionSupported(Class, Class)}.
 *
 * The {@code Converter.isDirectConversionSupported} method only reports
 * direct conversions that can be performed without any parsing or
 * formatting logic.  In the current implementation this includes:
 *
 * <ul>
 *   <li>Identity conversion (source and target are the same class)</li>
 *   <li>Primitive ↔ wrapper conversions for the same primitive type</li>
 * </ul>
 *
 * All other source/target pairs are considered not directly supported.
 */
public class Converter_isDirectConversionSupported_3_STest {

    @Test
    public void testIsDirectConversionSupported() {
        // Same type – always supported
        assertTrue(Converter.isDirectConversionSupported(Integer.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupported(String.class, String.class));
        assertTrue(Converter.isDirectConversionSupported(List.class, List.class));

        // Primitive ↔ wrapper conversions – supported
        assertTrue(Converter.isDirectConversionSupported(int.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupported(Integer.class, int.class));
        assertTrue(Converter.isDirectConversionSupported(boolean.class, Boolean.class));
        assertTrue(Converter.isDirectConversionSupported(Boolean.class, boolean.class));
        assertTrue(Converter.isDirectConversionSupported(double.class, Double.class));
        assertTrue(Converter.isDirectConversionSupported(Double.class, double.class));

        // All other conversions – not directly supported
        // String ↔ primitive/wrapper
        assertFalse(Converter.isDirectConversionSupported(String.class, int.class));
        assertFalse(Converter.isDirectConversionSupported(int.class, String.class));
        assertFalse(Converter.isDirectConversionSupported(String.class, Integer.class));
        assertFalse(Converter.isDirectConversionSupported(Integer.class, String.class));
        assertFalse(Converter.isDirectConversionSupported(String.class, Boolean.class));
        assertFalse(Converter.isDirectConversionSupported(Boolean.class, String.class));

        // Enum ↔ String
        assertFalse(Converter.isDirectConversionSupported(String.class, java.math.RoundingMode.class));
        assertFalse(Converter.isDirectConversionSupported(java.math.RoundingMode.class, String.class));

        // Unsupported conversions – should return false
        assertFalse(Converter.isDirectConversionSupported(List.class, Integer.class));
        assertFalse(Converter.isDirectConversionSupported(ArrayList.class, String.class));
        assertFalse(Converter.isDirectConversionSupported(java.util.Date.class, String.class));
    }
}
