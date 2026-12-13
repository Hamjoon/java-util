package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SBUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct simple conversion: String -> Integer (built‑in conversion)
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Unsupported conversion: String -> Thread (no conversion defined)
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));

        // 3. Collection conversion: List -> java.util.Set (collection conversion is always supported)
        assertTrue("List → Set should be supported as a collection conversion",
                converter.isConversionSupportedFor(java.util.List.class, java.util.Set.class));

        // 4. Array‑to‑array conversion where target component type is Object (always true)
        assertTrue("int[] → Object[] should be supported because target component is Object",
                converter.isConversionSupportedFor(int[].class, Object[].class));

        // 5. Array‑to‑array conversion where component conversion is required:
        //    Integer[] → Number[] (Integer is a subclass of Number, so inheritance conversion applies)
        assertTrue("Integer[] → Number[] should be supported via component inheritance conversion",
                converter.isConversionSupportedFor(Integer[].class, Number[].class));

        // 6. Array‑to‑array conversion where component conversion is NOT possible:
        //    String[] → Thread[] (no conversion from String to Thread)
        assertFalse("String[] → Thread[] should NOT be supported",
                converter.isConversionSupportedFor(String[].class, Thread[].class));
    }
}
