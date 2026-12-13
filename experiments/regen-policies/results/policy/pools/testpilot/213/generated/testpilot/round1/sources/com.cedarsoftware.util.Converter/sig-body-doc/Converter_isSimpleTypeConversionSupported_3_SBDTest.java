package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class Converter_isSimpleTypeConversionSupported_3_SBDTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // 1. Simple conversion that is known to be supported: String -> Integer
        assertTrue("String to Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));

        // 2. Identity conversion (same type) should be supported for simple types
        assertTrue("ZonedDateTime to ZonedDateTime (identity) should be supported",
                Converter.isSimpleTypeConversionSupported(ZonedDateTime.class, ZonedDateTime.class));

        // 3. Conversion involving arrays should always be false
        assertFalse("String[] to Integer[] should not be considered a simple type conversion",
                Converter.isSimpleTypeConversionSupported(String[].class, Integer[].class));

        // 4. Conversion involving collections should always be false
        assertFalse("List to Set should not be considered a simple type conversion",
                Converter.isSimpleTypeConversionSupported(List.class, Set.class));

        // 5. Conversion that is not supported at all (e.g., String -> Thread)
        assertFalse("String to Thread should not be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Thread.class));
    }
}
