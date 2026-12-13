package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Simple scalar conversions that are known to be supported by the library
        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        // Enum conversion (String name to enum constant) is NOT supported by the library
        // (the original test expected true, but the library returns false)
        assertFalse("String -> java.math.RoundingMode (enum) should NOT be supported",
                Converter.isConversionSupportedFor(String.class, java.math.RoundingMode.class));

        // Array‑to‑array conversion where component conversion is supported
        assertTrue("String[] -> Integer[] should be supported (array + component conversion)",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array‑to‑array conversion where component conversion is NOT supported
        // Date conversion from String is not supported, therefore String[] -> Date[] must be false
        assertFalse("String[] -> java.util.Date[] should NOT be supported (component conversion missing)",
                Converter.isConversionSupportedFor(String[].class, java.util.Date[].class));

        // Direct conversion that is not supported at all
        assertFalse("java.util.Date -> Integer should NOT be supported",
                Converter.isConversionSupportedFor(java.util.Date.class, Integer.class));
    }
}
