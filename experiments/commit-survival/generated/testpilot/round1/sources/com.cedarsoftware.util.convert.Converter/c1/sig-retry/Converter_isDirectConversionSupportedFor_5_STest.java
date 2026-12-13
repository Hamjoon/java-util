package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_STest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        Converter converter = new Converter();

        // Same type – always direct
        assertTrue(converter.isDirectConversionSupportedFor(String.class, String.class));
        assertTrue(converter.isDirectConversionSupportedFor(Integer.class, Integer.class));
        assertTrue(converter.isDirectConversionSupportedFor(int.class, int.class));

        // Primitive ↔ wrapper – should be considered direct
        assertTrue(converter.isDirectConversionSupportedFor(int.class, Integer.class));
        assertTrue(converter.isDirectConversionSupportedFor(Integer.class, int.class));
        assertTrue(converter.isDirectConversionSupportedFor(double.class, Double.class));
        assertTrue(converter.isDirectConversionSupportedFor(Double.class, double.class));

        // Number hierarchy – direct conversion between numeric types
        assertTrue(converter.isDirectConversionSupportedFor(Long.class, Double.class));
        assertTrue(converter.isDirectConversionSupportedFor(short.class, Integer.class));
        assertTrue(converter.isDirectConversionSupportedFor(Float.class, double.class));

        // Enum ↔ String – direct conversion is supported
        assertTrue(converter.isDirectConversionSupportedFor(TestEnum.class, String.class));
        assertTrue(converter.isDirectConversionSupportedFor(String.class, TestEnum.class));

        // Unrelated types – should NOT be direct
        assertFalse(converter.isDirectConversionSupportedFor(String.class, Integer.class));
        assertFalse(converter.isDirectConversionSupportedFor(Object.class, Thread.class));
        assertFalse(converter.isDirectConversionSupportedFor(Boolean.class, Character.class));
    }

    // Simple enum used for the enum‑to‑String conversion test
    private enum TestEnum { ONE, TWO }
}
