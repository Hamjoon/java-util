package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Direct conversion supported by the default converter
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        // Reverse conversion (String -> Integer) is also supported
        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Inheritance: Integer extends Number, but the converter does not treat
        // inheritance as a conversion. Therefore this should be reported as NOT supported.
        assertFalse("Integer -> Number (inheritance) should NOT be supported",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Interface inheritance: ArrayList implements List, but the converter does not
        // treat interface inheritance as a conversion. Therefore this should be reported as NOT supported.
        assertFalse("ArrayList -> List (interface inheritance) should NOT be supported",
                Converter.isConversionSupportedFor(java.util.ArrayList.class, java.util.List.class));

        // Unsupported conversion: there is no built‑in conversion from String to java.util.List
        assertFalse("String -> List should NOT be supported",
                Converter.isConversionSupportedFor(String.class, java.util.List.class));

        // Unsupported conversion: converting from a primitive type wrapper to an unrelated type
        assertFalse("Boolean -> java.time.LocalDate should NOT be supported",
                Converter.isConversionSupportedFor(Boolean.class, java.time.LocalDate.class));
    }
}
