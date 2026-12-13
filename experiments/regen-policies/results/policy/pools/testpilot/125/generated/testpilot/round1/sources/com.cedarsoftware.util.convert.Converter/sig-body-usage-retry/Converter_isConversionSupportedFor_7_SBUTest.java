package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashSet;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_7_SBUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Simple type conversion (String -> Integer) – should be supported
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Collection conversion (ArrayList -> HashSet) – should be supported
        assertTrue("ArrayList → HashSet should be supported",
                converter.isConversionSupportedFor(ArrayList.class, HashSet.class));

        // 3. Array conversion where target component type is Object – should be supported
        assertTrue("String[] → Object[] should be supported",
                converter.isConversionSupportedFor(String[].class, Object[].class));

        // 4. Array conversion where component conversion is needed (Integer[] → Number[]) – should be supported
        assertTrue("Integer[] → Number[] should be supported",
                converter.isConversionSupportedFor(Integer[].class, Number[].class));

        // 5. Unsupported conversion (String -> Thread) – should NOT be supported
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
