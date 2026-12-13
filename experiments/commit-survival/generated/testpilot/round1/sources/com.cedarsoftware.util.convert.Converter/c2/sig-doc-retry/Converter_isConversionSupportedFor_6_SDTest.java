package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Fixed test class – the {@link Converter} now requires a {@link ConverterOptions}
 * instance for construction.  The test otherwise remains unchanged.
 */
public class Converter_isConversionSupportedFor_6_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class no longer has a no‑arg constructor; it now requires
        // a ConverterOptions object.  Using the default options is sufficient for
        // the purposes of this test.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion: Integer -> String (e.g., 123 -> "123")
        assertTrue("Integer to String should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // Direct conversion: String -> Integer (e.g., "456" -> 456)
        assertTrue("String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // Unsupported conversion: String -> Date (no built‑in converter)
        assertFalse("String to Date should NOT be supported",
                converter.isConversionSupportedFor(String.class, Date.class));

        // Inheritance based conversion: Integer (subclass) -> Number (superclass)
        assertTrue("Integer to Number should be supported via inheritance",
                converter.isConversionSupportedFor(Integer.class, Number.class));

        // Interface based conversion: ArrayList (implements List) -> List
        assertTrue("ArrayList to List should be supported via interface inheritance",
                converter.isConversionSupportedFor(ArrayList.class, List.class));
    }
}
