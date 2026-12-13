package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 * The single test method covers the main decision branches:
 * <ul>
 *   <li>Direct conversion (String → Integer)</li>
 *   <li>Unsupported direct conversion (String → Thread)</li>
 *   <li>Collection conversion (ArrayList → Set)</li>
 *   <li>Array‑to‑array conversion where component conversion is supported (String[] → Integer[])</li>
 *   <li>Array‑to‑array conversion where component conversion is NOT supported (Thread[] → Integer[])</li>
 *   <li>Inheritance‑based conversion (ArrayList → List)</li>
 * </ul>
 */
public class Converter_isConversionSupportedFor_7_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Converter requires a ConverterOptions instance; use the default options.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1. Direct conversion: String → Integer (should be supported)
        assertTrue("Direct conversion String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion not supported: String → Thread
        assertFalse("Direct conversion String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));

        // 3. Collection conversion: ArrayList → Set (should be supported)
        assertTrue("Collection conversion ArrayList → Set should be supported",
                converter.isConversionSupportedFor(ArrayList.class, Set.class));

        // 4. Array‑to‑array conversion with supported component conversion:
        //    String[] → Integer[] (String → Integer is supported)
        assertTrue("Array conversion String[] → Integer[] should be supported",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 5. Array‑to‑array conversion with unsupported component conversion:
        //    Thread[] → Integer[] (Thread → Integer is NOT supported)
        assertFalse("Array conversion Thread[] → Integer[] should NOT be supported",
                converter.isConversionSupportedFor(Thread[].class, Integer[].class));

        // 6. Inheritance‑based conversion: ArrayList (subclass) → List (interface)
        assertTrue("Inheritance conversion ArrayList → List should be supported",
                converter.isConversionSupportedFor(ArrayList.class, List.class));
    }
}
