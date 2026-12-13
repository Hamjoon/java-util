package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Simple conversion that is supported (String → Integer)
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Simple conversion that is NOT supported (String → Thread)
        assertFalse("String → Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // Array‑to‑array conversion where both the array conversion and the component conversion are supported
        // (String[] → Integer[])
        assertTrue("String[] → Integer[] should be supported",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array‑to‑array conversion where the component conversion is NOT supported
        // (String[] → Thread[])
        assertFalse("String[] → Thread[] should NOT be supported (component conversion fails)",
                Converter.isConversionSupportedFor(String[].class, Thread[].class));

        // Source is an array but target is not an array – should be unsupported
        assertFalse("String[] → Integer (non‑array) should NOT be supported",
                Converter.isConversionSupportedFor(String[].class, Integer.class));

        // Source is not an array but target is an array – should be unsupported
        assertFalse("String → Integer[] (array) should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Integer[].class));
    }
}
