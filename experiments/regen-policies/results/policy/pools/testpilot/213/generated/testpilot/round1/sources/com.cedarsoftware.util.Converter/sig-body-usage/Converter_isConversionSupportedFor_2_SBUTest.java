package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Known direct conversion: String → Integer
        assertTrue("String to Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Known direct conversion: String → Long
        assertTrue("String to Long should be supported",
                Converter.isConversionSupportedFor(String.class, Long.class));

        // Inheritance lookup: Integer (subclass) → Number (superclass)
        assertTrue("Integer to Number should be supported via inheritance",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Identity conversion: String → String
        assertTrue("String to String should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));

        // Unsupported conversion: String → Thread (no converter registered)
        assertFalse("String to Thread should not be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Null arguments – the API is expected to reject nulls with NPE
        try {
            Converter.isConversionSupportedFor(null, Integer.class);
            fail("Expected NullPointerException for null source class");
        } catch (NullPointerException ignored) {
            // expected
        }

        try {
            Converter.isConversionSupportedFor(String.class, null);
            fail("Expected NullPointerException for null target class");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
