package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // Same class – conversion is trivially supported
        assertTrue("Conversion from String to String should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));

        // Primitive wrapper conversions (via built‑in Convert implementations)
        assertTrue("Conversion from Integer to String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("Conversion from String to Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Conversion from Boolean to String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));
        assertTrue("Conversion from String to Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        // Conversions that are known to be unsupported
        assertFalse("Conversion from String to Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));
        assertFalse("Conversion from Object to Thread should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Thread.class));

        // A more complex but supported conversion: List to Set (via collection conversion)
        assertTrue("Conversion from java.util.ArrayList to java.util.HashSet should be supported",
                Converter.isConversionSupportedFor(java.util.ArrayList.class, java.util.HashSet.class));

        // Null arguments – the method is expected to return false rather than throw NPE
        // (the actual implementation returns false for null source or target)
        assertFalse("Conversion with null source should NOT be supported",
                Converter.isConversionSupportedFor(null, String.class));
        assertFalse("Conversion with null target should NOT be supported",
                Converter.isConversionSupportedFor(String.class, null));
        assertFalse("Conversion with both null should NOT be supported",
                Converter.isConversionSupportedFor(null, null));
    }
}
