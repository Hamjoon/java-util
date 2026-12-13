package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Direct conversion that the library knows about: String -> Integer
        assertTrue("String should be convertible to Integer",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Inheritance based conversion: Integer (source) -> Number (target)
        // No actual conversion is required because Integer is a Number, so it should be reported as supported.
        assertTrue("Integer should be convertible to its superclass Number",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // A conversion that is not supported by the library: String -> Thread
        assertFalse("String should NOT be convertible to Thread",
                Converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
