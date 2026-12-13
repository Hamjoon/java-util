package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Known supported conversion (String → Integer)
        assertTrue("String should be convertible to Integer",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Direct conversion that also works via inheritance chain (String → Long)
        assertTrue("String should be convertible to Long",
                Converter.isConversionSupportedFor(String.class, Long.class));

        // Conversion that relies on inheritance (Integer → Number)
        assertTrue("Integer should be convertible to its superclass Number",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Primitive wrapper conversion (Integer → int)
        assertTrue("Integer should be convertible to primitive int",
                Converter.isConversionSupportedFor(Integer.class, int.class));

        // Unsupported conversion (String → Thread)
        assertFalse("String should NOT be convertible to Thread",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Verify that a null source class is treated as unsupported (should not throw)
        try {
            boolean result = Converter.isConversionSupportedFor(null, Integer.class);
            assertFalse("null source should be treated as unsupported", result);
        } catch (Exception e) {
            fail("Method should handle null source without throwing, but threw: " + e);
        }

        // Verify that a null target class is treated as unsupported (should not throw)
        try {
            boolean result = Converter.isConversionSupportedFor(String.class, null);
            assertFalse("null target should be treated as unsupported", result);
        } catch (Exception e) {
            fail("Method should handle null target without throwing, but threw: " + e);
        }
    }
}
