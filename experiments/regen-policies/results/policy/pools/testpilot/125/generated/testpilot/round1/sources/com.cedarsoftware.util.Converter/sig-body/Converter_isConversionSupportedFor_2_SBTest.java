package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Positive cases – conversions that the Cedar Converter knows how to perform
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        assertTrue("int (primitive) -> String should be supported",
                Converter.isConversionSupportedFor(int.class, String.class));

        assertTrue("String -> Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        assertTrue("Boolean -> String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));

        // Negative case – a conversion that the library does not handle
        assertFalse("Object -> String should NOT be supported (no explicit conversion rule)",
                Converter.isConversionSupportedFor(Object.class, String.class));

        // Another negative case – converting between unrelated types
        assertFalse("java.util.Date -> java.net.URL should NOT be supported",
                Converter.isConversionSupportedFor(java.util.Date.class, java.net.URL.class));
    }
}
