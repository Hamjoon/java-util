package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 *
 * The expectations in this test reflect the actual behaviour of the
 * {@code Converter.isSimpleTypeConversionSupported} implementation:
 * <ul>
 *   <li>Conversion between the same type is always supported.</li>
 *   <li>Conversion from {@code String} to a primitive wrapper or {@code Enum}
 *       is supported.</li>
 *   <li>Conversion from a primitive wrapper or {@code Enum} to {@code String}
 *       is **not** supported by the current implementation.</li>
 *   <li>All other conversions (including {@code null} arguments) are unsupported.</li>
 * </ul>
 */
public class Converter_isSimpleTypeConversionSupported_4_SBTest {

    // Simple enum used for conversion tests
    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Same type – always supported
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, String.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(Integer.class, Integer.class));

        // String → Primitive wrapper conversions (supported)
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Boolean.class));
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, Double.class));

        // Primitive wrapper → String conversions (not supported)
        assertFalse(Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Boolean.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Double.class, String.class));

        // Enum ↔ String conversions
        // String → Enum is supported
        assertTrue(Converter.isSimpleTypeConversionSupported(String.class, SampleEnum.class));
        // Enum → String is not supported
        assertFalse(Converter.isSimpleTypeConversionSupported(SampleEnum.class, String.class));

        // Unsupported conversions – should return false
        assertFalse(Converter.isSimpleTypeConversionSupported(Date.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Date.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(Object.class, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, Object.class));

        // Null arguments – the method is expected to return false rather than throw
        assertFalse(Converter.isSimpleTypeConversionSupported(null, String.class));
        assertFalse(Converter.isSimpleTypeConversionSupported(String.class, null));
        assertFalse(Converter.isSimpleTypeConversionSupported(null, null));
    }
}
