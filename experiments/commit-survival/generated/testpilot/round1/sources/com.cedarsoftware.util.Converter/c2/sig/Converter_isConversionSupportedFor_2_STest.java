package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // Positive cases – conversions that the Cedar Converter knows how to perform
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        assertTrue("Integer → String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        assertTrue("String → Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        // Negative cases – conversions that are not defined in the default converter
        assertFalse("String → Object should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Object.class));

        assertFalse("Object → Integer should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Integer.class));

        // Edge case – null arguments should safely return false rather than throwing
        assertFalse("null source class should return false",
                Converter.isConversionSupportedFor(null, Integer.class));

        assertFalse("null target class should return false",
                Converter.isConversionSupportedFor(String.class, null));

        assertFalse("both arguments null should return false",
                Converter.isConversionSupportedFor(null, null));
    }
}
