package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.LinkedList;

/**
 * Tests for {@link Converter#isDirectConversionSupported(Class, Class)}.
 */
public class Converter_isDirectConversionSupported_6_SBUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // -----------------------------------------------------------------
        // 1. Direct conversion that is defined in the internal conversion map
        // -----------------------------------------------------------------
        // String -> Integer is a built‑in direct conversion
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // Integer -> String is also a built‑in direct conversion
        assertTrue("Integer → String should be directly supported",
                converter.isDirectConversionSupported(Integer.class, String.class));

        // -----------------------------------------------------------------
        // 2. Direct conversion should NOT follow inheritance hierarchy
        // -----------------------------------------------------------------
        // Number is a super‑type of Integer, but there is no direct entry for
        // Number → Integer in the conversion map, so it must be false.
        assertFalse("Number → Integer should NOT be directly supported",
                converter.isDirectConversionSupported(Number.class, Integer.class));

        // -----------------------------------------------------------------
        // 3. Collection conversion – both source and target are collections
        // -----------------------------------------------------------------
        // Any Collection → any other Collection is considered a collection conversion.
        assertTrue("ArrayList → LinkedList should be directly supported as a collection conversion",
                converter.isDirectConversionSupported(ArrayList.class, LinkedList.class));

        // -----------------------------------------------------------------
        // 4. Array conversion – component types must be directly convertible
        // -----------------------------------------------------------------
        // String[] → Integer[] should be true because String → Integer is direct.
        assertTrue("String[] → Integer[] should be directly supported (component conversion)",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // Integer[] → String[] should also be true.
        assertTrue("Integer[] → String[] should be directly supported (component conversion)",
                converter.isDirectConversionSupported(Integer[].class, String[].class));

        // String[] → Long[] should be false because String → Long is not a direct conversion
        // (the library only defines String → Integer, Double, Float, Boolean, etc.).
        assertFalse("String[] → Long[] should NOT be directly supported (component conversion fails)",
                converter.isDirectConversionSupported(String[].class, Long[].class));

        // -----------------------------------------------------------------
        // 5. Non‑convertible types – should return false
        // -----------------------------------------------------------------
        // Arbitrary unrelated classes should not be considered directly convertible.
        assertFalse("String → Thread should NOT be directly supported",
                converter.isDirectConversionSupported(String.class, Thread.class));
    }
}
