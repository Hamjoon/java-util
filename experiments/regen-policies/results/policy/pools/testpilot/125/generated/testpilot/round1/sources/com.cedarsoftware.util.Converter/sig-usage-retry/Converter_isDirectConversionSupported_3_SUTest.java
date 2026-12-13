package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_3_SUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // Positive cases – these conversions are registered directly in the Converter
        assertTrue("String → Integer should be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be a direct conversion",
                Converter.isDirectConversionSupported(Integer.class, String.class));
        assertTrue("String → Long should be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Long.class));
        assertTrue("String → Boolean should be a direct conversion",
                Converter.isDirectConversionSupported(String.class, Boolean.class));

        // Additional positive case – Integer → Long is also a direct conversion in the current implementation
        assertTrue("Integer → Long should be a direct conversion (Number widening)",
                Converter.isDirectConversionSupported(Integer.class, Long.class));

        // Negative cases – either not registered directly or inheritance would be required
        assertFalse("Object → String is not a direct conversion",
                Converter.isDirectConversionSupported(Object.class, String.class));
        assertFalse("String → Object is not a direct conversion",
                Converter.isDirectConversionSupported(String.class, Object.class));

        // Null handling – the method should safely return false for null arguments
        assertFalse("null source should return false",
                Converter.isDirectConversionSupported(null, String.class));
        assertFalse("null target should return false",
                Converter.isDirectConversionSupported(String.class, null));
        assertFalse("both arguments null should return false",
                Converter.isDirectConversionSupported(null, null));
    }
}
