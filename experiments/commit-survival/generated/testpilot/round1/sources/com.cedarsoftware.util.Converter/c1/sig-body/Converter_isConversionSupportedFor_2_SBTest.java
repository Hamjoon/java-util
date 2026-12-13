package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBTest {

    @Test
    public void testIsConversionSupportedFor() {
        // ----- Positive cases: conversions that the library is known to support -----
        // String → Integer (numeric parsing)
        assertTrue("String to Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Integer → String (toString)
        assertTrue("Integer to String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        // String → Boolean (true/false parsing)
        assertTrue("String to Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));

        // Boolean → String
        assertTrue("Boolean to String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));

        // Integer → Double (numeric widening)
        assertTrue("Integer to Double should be supported",
                Converter.isConversionSupportedFor(Integer.class, Double.class));

        // Double → Integer (numeric narrowing)
        assertTrue("Double to Integer should be supported",
                Converter.isConversionSupportedFor(Double.class, Integer.class));

        // Primitive int → Integer (autoboxing)
        assertTrue("int to Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));

        // Primitive boolean → Boolean (autoboxing)
        assertTrue("boolean to Boolean should be supported",
                Converter.isConversionSupportedFor(boolean.class, Boolean.class));

        // ----- Negative cases: conversions that the library does NOT support -----
        // String → Thread (no logical conversion)
        assertFalse("String to Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Thread → String (no logical conversion)
        assertFalse("Thread to String should NOT be supported",
                Converter.isConversionSupportedFor(Thread.class, String.class));

        // java.util.Date → Thread (unrelated types)
        assertFalse("Date to Thread should NOT be supported",
                Converter.isConversionSupportedFor(java.util.Date.class, Thread.class));
    }
}
