package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Fixed test for {@link Converter#isConversionSupportedFor(Class, Class)}.
 * The original test failed because {@link Converter} does not have a no‑arg
 * constructor – it requires a {@link ConverterOptions} instance.
 */
public class Converter_isConversionSupportedFor_7_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Direct conversion that is supported (String -> Integer)
        assertTrue("String should be convertible to Integer",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // Direct conversion that is NOT supported (String -> Date)
        assertFalse("String should NOT be convertible to Date",
                converter.isConversionSupportedFor(String.class, Date.class));

        // Array‑to‑array conversion where component conversion is supported (String[] -> Integer[])
        assertTrue("String[] should be convertible to Integer[] (component conversion supported)",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array‑to‑array conversion where component conversion is NOT supported (String[] -> Date[])
        assertFalse("String[] should NOT be convertible to Date[] (component conversion not supported)",
                converter.isConversionSupportedFor(String[].class, Date[].class));

        // Mismatched source/target types (array to non‑array)
        assertFalse("String[] should NOT be convertible to Integer (type mismatch)",
                converter.isConversionSupportedFor(String[].class, Integer.class));

        // Mismatched source/target types (non‑array to array)
        assertFalse("String should NOT be convertible to Integer[] (type mismatch)",
                converter.isConversionSupportedFor(String.class, Integer[].class));
    }
}
