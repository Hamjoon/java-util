package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.util.Collection;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_6_SBTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct simple conversion: Integer -> String (should be supported)
        assertTrue("Integer to String should be supported",
                converter.isSimpleTypeConversionSupported(Integer.class, String.class));

        // 2. Direct simple conversion: String -> Integer (should be supported)
        assertTrue("String to Integer should be supported",
                converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 3. Array types are not handled by this method (should be false)
        assertFalse("int[] to String should not be supported",
                converter.isSimpleTypeConversionSupported(int[].class, String.class));
        assertFalse("String to int[] should not be supported",
                converter.isSimpleTypeConversionSupported(String.class, int[].class));

        // 4. Collection types are not handled by this method (should be false)
        assertFalse("List to String should not be supported",
                converter.isSimpleTypeConversionSupported(List.class, String.class));
        assertFalse("String to List should not be supported",
                converter.isSimpleTypeConversionSupported(String.class, List.class));

        // 5. Special case: source is Number.class – conversion should be delegated via Long
        // Verify that Number -> Integer is reported as supported
        assertTrue("Number to Integer should be supported via Long delegation",
                converter.isSimpleTypeConversionSupported(Number.class, Integer.class));

        // 6. Unsupported conversion: Boolean -> java.util.Date (no built‑in simple conversion)
        assertFalse("Boolean to Date should not be supported",
                converter.isSimpleTypeConversionSupported(Boolean.class, java.util.Date.class));
    }
}
