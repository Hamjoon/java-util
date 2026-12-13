package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_6_STest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion between primitive and wrapper should be supported
        assertTrue("int -> Integer should be supported",
                converter.isDirectConversionSupported(int.class, Integer.class));
        assertTrue("Integer -> int should be supported",
                converter.isDirectConversionSupported(Integer.class, int.class));

        // Direct conversion between numeric types (e.g., Integer -> Long) is supported
        assertTrue("Integer -> Long should be supported",
                converter.isDirectConversionSupported(Integer.class, Long.class));

        // Direct conversion between String and primitive/wrapper types is supported
        assertTrue("String -> Integer should be supported",
                converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                converter.isDirectConversionSupported(Integer.class, String.class));

        // Direct conversion between Enum and String is supported
        assertTrue("Enum -> String should be supported",
                converter.isDirectConversionSupported(TestEnum.class, String.class));
        assertTrue("String -> Enum should be supported",
                converter.isDirectConversionSupported(String.class, TestEnum.class));

        // Conversion that requires more than a simple cast should NOT be reported as direct
        assertFalse("Object -> Integer should NOT be supported directly",
                converter.isDirectConversionSupported(Object.class, Integer.class));
        assertFalse("List -> Set should NOT be supported directly",
                converter.isDirectConversionSupported(java.util.List.class, java.util.Set.class));
    }

    // Simple enum for testing Enum ↔ String conversion
    private enum TestEnum { ONE, TWO }
}
