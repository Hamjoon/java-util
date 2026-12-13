package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_STest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        // Same type – always direct
        assertTrue(Converter.isDirectConversionSupportedFor(String.class, String.class));
        assertTrue(Converter.isDirectConversionSupportedFor(Integer.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupportedFor(int.class, int.class));

        // Primitive ↔ wrapper – should be considered direct
        assertTrue(Converter.isDirectConversionSupportedFor(int.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupportedFor(Integer.class, int.class));
        assertTrue(Converter.isDirectConversionSupportedFor(double.class, Double.class));
        assertTrue(Converter.isDirectConversionSupportedFor(Double.class, double.class));

        // Number hierarchy – direct conversion between numeric types
        assertTrue(Converter.isDirectConversionSupportedFor(Long.class, Double.class));
        assertTrue(Converter.isDirectConversionSupportedFor(short.class, Integer.class));
        assertTrue(Converter.isDirectConversionSupportedFor(Float.class, double.class));

        // Enum ↔ String – direct conversion is supported
        assertTrue(Converter.isDirectConversionSupportedFor(TestEnum.class, String.class));
        assertTrue(Converter.isDirectConversionSupportedFor(String.class, TestEnum.class));

        // Unrelated types – should NOT be direct
        assertFalse(Converter.isDirectConversionSupportedFor(String.class, Integer.class));
        assertFalse(Converter.isDirectConversionSupportedFor(Object.class, Thread.class));
        assertFalse(Converter.isDirectConversionSupportedFor(Boolean.class, Character.class));
    }

    // Simple enum used for the enum‑to‑String conversion test
    private enum TestEnum { ONE, TWO }
}
