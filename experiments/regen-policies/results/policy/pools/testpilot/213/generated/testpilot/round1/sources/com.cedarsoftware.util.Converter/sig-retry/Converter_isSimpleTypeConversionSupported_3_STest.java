package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_3_STest {

    // Sample enum for testing enum‑related conversions
    private enum TestEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // ----- Positive cases – conversions that the library claims to support -----
        // Number ↔ Number (only the same type, including primitive ↔ wrapper)
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(int.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, int.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(int.class, int.class));

        // String ↔ Number (any numeric wrapper ↔ String)
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Double.class, String.class));

        // String ↔ Boolean (any boolean wrapper ↔ String)
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Boolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(boolean.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, boolean.class));

        // Enum ↔ String (both directions)
        assertTrue(Converter.isSimpleTypeConversionSupported(TestEnum.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, TestEnum.class));

        // ----- Negative cases – conversions that are NOT considered simple -----
        // Arbitrary object types are not simple
        assertFalse(Converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // Cross‑numeric conversions (different numeric types) are not simple
        assertFalse(Converter.isSimpleTypeConversionSupported(Integer.class, Long.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(int.class, long.class));

        // Void type is not a simple convertible type
        assertFalse(Converter.isSimpleTypeConversionSupported(Void.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Void.class));
    }
}
