package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_4_STest {

    // Simple enum used for conversion tests
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // ---- Positive cases (should be supported) ----
        // Number ↔ String
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));

        // Boolean ↔ String
        assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Boolean.class));

        // Char ↔ String
        assertTrue(Converter.isSimpleTypeConversionSupported(Character.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Character.class));

        // Enum ↔ String
        assertTrue(Converter.isSimpleTypeConversionSupported(SampleEnum.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, SampleEnum.class));

        // ---- Negative cases (should NOT be supported) ----
        // Number ↔ Number (not considered a simple conversion by the library)
        assertFalse(Converter.isSimpleTypeConversionSupported(Integer.class, Long.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Double.class, Float.class));

        // Arbitrary object types
        assertFalse(Converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // Incompatible primitive wrappers
        assertFalse(Converter.isSimpleTypeConversionSupported(Integer.class, Boolean.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Boolean.class, Integer.class));

        // Enum ↔ unrelated type
        assertFalse(Converter.isSimpleTypeConversionSupported(SampleEnum.class, Integer.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Integer.class, SampleEnum.class));
    }
}
