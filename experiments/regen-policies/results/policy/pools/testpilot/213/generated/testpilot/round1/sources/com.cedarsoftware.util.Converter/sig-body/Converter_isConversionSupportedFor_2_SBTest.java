package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Supported conversions
        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("Boolean -> String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String -> String (identity) should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));
        assertTrue("int (primitive) -> Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer -> int (primitive) should be supported",
                Converter.isConversionSupportedFor(Integer.class, int.class));

        // Unsupported conversions
        assertFalse("Thread -> Integer should NOT be supported",
                Converter.isConversionSupportedFor(Thread.class, Integer.class));
        assertFalse("Object -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Thread.class));
        assertFalse("String -> Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Null handling – the method is expected to return false rather than throw
        assertFalse("null source should return false",
                Converter.isConversionSupportedFor(null, String.class));
        assertFalse("null target should return false",
                Converter.isConversionSupportedFor(String.class, null));
        assertFalse("both null should return false",
                Converter.isConversionSupportedFor(null, null));
    }
}
