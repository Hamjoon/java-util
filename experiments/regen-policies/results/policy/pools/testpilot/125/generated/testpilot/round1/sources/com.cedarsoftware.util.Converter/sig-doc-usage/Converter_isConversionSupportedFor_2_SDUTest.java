package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // 1. Direct conversion that is known to be supported (String -> Integer)
        assertTrue("String to Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Inherited conversion: Integer (source) to Number (target) – should be true because
        //    Integer extends Number and the converter looks up the inheritance chain.
        assertTrue("Integer to Number (via inheritance) should be supported",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // 3. Array conversion where both the array conversion and the component conversion are supported:
        //    String[] -> Integer[] (String to Integer is supported, array‑to‑array conversion is also supported)
        assertTrue("String[] to Integer[] should be supported (array + component conversion)",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 4. Array conversion where the component conversion is NOT supported:
        //    String[] -> Thread[] – Thread cannot be created from a String, so the overall conversion must be false.
        assertFalse("String[] to Thread[] should NOT be supported (component conversion missing)",
                Converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 5. Completely unsupported conversion: String -> Thread (no direct, collection, or inheritance path)
        assertFalse("String to Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
