package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // 1. Direct conversion that is known to be supported: String -> Integer
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion that is not supported: String -> Thread (no conversion defined)
        assertFalse("String → Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));

        // 3. Array‑to‑array conversion where component conversion is supported: String[] -> Integer[]
        assertTrue("String[] → Integer[] should be supported (array + component conversion)",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 4. Array‑to‑array conversion where component conversion is NOT supported: String[] -> Thread[]
        assertFalse("String[] → Thread[] should NOT be supported (component conversion missing)",
                Converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 5. Inherited conversion: Integer (subclass of Number) → Number (superclass)
        // The method should recognise that a subclass can be assigned to its superclass.
        assertTrue("Integer → Number should be supported via inheritance",
                Converter.isConversionSupportedFor(Integer.class, Number.class));
    }
}
