package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Known supported conversions
        assertTrue("String -> Integer should be supported", Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer -> String should be supported", Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("String -> Boolean should be supported", Converter.isConversionSupportedFor(String.class, Boolean.class));
        assertTrue("Boolean -> String should be supported", Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String -> Double should be supported", Converter.isConversionSupportedFor(String.class, Double.class));
        assertTrue("Double -> String should be supported", Converter.isConversionSupportedFor(Double.class, String.class));

        // Known unsupported conversions
        assertFalse("Object -> Thread should NOT be supported", Converter.isConversionSupportedFor(Object.class, Thread.class));
        assertFalse("Thread -> Object should NOT be supported", Converter.isConversionSupportedFor(Thread.class, Object.class));
        assertFalse("String -> Thread should NOT be supported", Converter.isConversionSupportedFor(String.class, Thread.class));

        // Null handling – the method should safely return false for null arguments
        assertFalse("null source should NOT be supported", Converter.isConversionSupportedFor(null, String.class));
        assertFalse("null target should NOT be supported", Converter.isConversionSupportedFor(String.class, null));
        assertFalse("both null should NOT be supported", Converter.isConversionSupportedFor(null, null));
    }
}
