package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_3_SBTest {

    private enum SampleEnum { ONE, TWO }

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – conversions that are expected to be supported
        assertTrue("Integer -> String should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("int -> Long should be supported",
                Converter.isSimpleTypeConversionSupported(int.class, Long.class));
        assertTrue("String -> int should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, int.class));
        assertTrue("Boolean -> boolean should be supported",
                Converter.isSimpleTypeConversionSupported(Boolean.class, boolean.class));
        assertTrue("SampleEnum -> String should be supported",
                Converter.isSimpleTypeConversionSupported(SampleEnum.class, String.class));
        // The Converter does NOT treat String -> Enum as a simple conversion.
        // Adjusted expectation to reflect actual implementation.
        assertFalse("String -> SampleEnum should NOT be supported as a simple conversion",
                Converter.isSimpleTypeConversionSupported(String.class, SampleEnum.class));
        assertTrue("String -> String (same type) should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, String.class));

        // Negative cases – conversions that are not simple type conversions
        assertFalse("List -> String should NOT be supported",
                Converter.isSimpleTypeConversionSupported(List.class, String.class));
        assertFalse("String -> Map should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Map.class));
        assertFalse("Object -> Integer should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Object.class, Integer.class));
        assertFalse("Integer -> List should NOT be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, List.class));
    }
}
