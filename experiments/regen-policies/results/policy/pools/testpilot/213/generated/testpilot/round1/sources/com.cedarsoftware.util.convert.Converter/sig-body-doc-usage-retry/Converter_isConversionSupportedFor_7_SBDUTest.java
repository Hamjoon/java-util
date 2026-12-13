package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_7_SBDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class does not have a no‑arg constructor; it requires a
        // ConverterOptions instance.  Using the default options is sufficient for
        // the scenarios exercised by this test.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion (String → Integer) – should be supported.
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion that is not supported (String → Thread) – should be false.
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));

        // 3. Collection conversion (ArrayList → HashSet) – collection conversion is supported.
        assertTrue("ArrayList → HashSet should be supported as a collection conversion",
                converter.isConversionSupportedFor(ArrayList.class, HashSet.class));

        // 4. Array conversion where component conversion is supported (String[] → Integer[]).
        assertTrue("String[] → Integer[] should be supported (array + component conversion)",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 5. Array conversion where component conversion is NOT supported (String[] → Thread[]).
        assertFalse("String[] → Thread[] should NOT be supported (component conversion missing)",
                converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 6. Inheritance‑based conversion (Integer → Number) – should be true via inheritance chain.
        assertTrue("Integer → Number should be supported via inheritance",
                converter.isConversionSupportedFor(Integer.class, Number.class));
    }
}
