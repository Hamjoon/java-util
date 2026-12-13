package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_STest {

    @Test
    public void testIsConversionSupportedFor() {
        // Same class – conversion is trivially supported
        assertTrue("Conversion of a type to itself should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));

        // Primitive ↔ wrapper conversions
        assertTrue("int → Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int should be supported",
                Converter.isConversionSupportedFor(Integer.class, int.class));

        // Common built‑in conversions
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));
        assertTrue("String → Boolean should be supported",
                Converter.isConversionSupportedFor(String.class, Boolean.class));
        assertTrue("Boolean → String should be supported",
                Converter.isConversionSupportedFor(Boolean.class, String.class));

        // Array conversion (String[] → Object[])
        assertTrue("String[] → Object[] should be supported",
                Converter.isConversionSupportedFor(String[].class, Object[].class));

        // Unsupported conversion – there is no generic way to turn a Thread into a String
        assertFalse("Thread → String should NOT be supported",
                Converter.isConversionSupportedFor(Thread.class, String.class));

        // Unsupported conversion – converting a Collection to a primitive type
        assertFalse("List → int should NOT be supported",
                Converter.isConversionSupportedFor(java.util.List.class, int.class));

        // Null arguments – the method is expected to return false when either argument is null
        assertFalse("null source should NOT be supported",
                Converter.isConversionSupportedFor(null, String.class));
        assertFalse("null target should NOT be supported",
                Converter.isConversionSupportedFor(String.class, null));
        assertFalse("both null should NOT be supported",
                Converter.isConversionSupportedFor(null, null));
    }
}
