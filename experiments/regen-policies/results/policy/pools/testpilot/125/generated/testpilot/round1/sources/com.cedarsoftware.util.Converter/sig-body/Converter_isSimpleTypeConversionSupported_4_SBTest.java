package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_4_SBTest {

    // Simple enum used for conversion tests
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Same type – always supported
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, Integer.class));

        // Primitive wrapper ↔ String conversions
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Boolean.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Boolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Double.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));

        // Enum ↔ String conversions
        assertTrue(Converter.isSimpleTypeConversionSupported(SampleEnum.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, SampleEnum.class));

        // Unsupported conversions – should return false
        assertFalse(Converter.isSimpleTypeConversionSupported(Date.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Date.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // Null arguments – the method is expected to return false rather than throw
        // (the actual implementation treats null as unsupported)
        assertFalse(Converter.isSimpleTypeConversionSupported(null, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, null));
        assertFalse(Converter.isSimpleTypeConversionSupported(null, null));
    }
}
