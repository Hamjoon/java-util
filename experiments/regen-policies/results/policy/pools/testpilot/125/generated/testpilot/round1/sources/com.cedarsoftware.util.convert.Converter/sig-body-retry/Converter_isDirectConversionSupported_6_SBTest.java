package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Tests for {@link Converter#isDirectConversionSupported(Class, Class)}.
 * The test covers:
 * <ul>
 *   <li>Direct conversion defined in the internal conversion map (String → Integer).</li>
 *   <li>Array‑to‑array conversion where component types are themselves directly convertible
 *       (String[] → Integer[]).</li>
 *   <li>Collection conversion (ArrayList → HashSet) which is handled by the collection‑conversion
 *       logic inside the method.</li>
 *   <li>A negative case where no conversion path exists (String → Thread).</li>
 * </ul>
 */
public class Converter_isDirectConversionSupported_6_SBTest {

    @Test
    public void testIsDirectConversionSupported() {
        // Converter requires a ConverterOptions instance; use the default options.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1. Direct conversion: String → Integer (should be true)
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // 2. Array conversion: String[] → Integer[]
        // The method should recurse to the component types and return true.
        assertTrue("String[] → Integer[] should be directly supported via component conversion",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // 3. Collection conversion: ArrayList → HashSet
        // The converter treats many collection conversions as supported.
        assertTrue("ArrayList → HashSet should be directly supported as a collection conversion",
                converter.isDirectConversionSupported(ArrayList.class, HashSet.class));

        // 4. Negative case: String → Thread (no conversion defined)
        assertFalse("String → Thread should NOT be directly supported",
                converter.isDirectConversionSupported(String.class, Thread.class));
    }
}
