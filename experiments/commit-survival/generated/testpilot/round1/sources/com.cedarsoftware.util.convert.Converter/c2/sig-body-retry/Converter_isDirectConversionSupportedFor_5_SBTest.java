package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_SBTest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        // The Converter class now requires a ConverterOptions instance.
        Converter converter = new Converter(new ConverterOptions());

        // Primitive to wrapper – should be supported (both become Integer.class)
        assertTrue("int -> Integer should be supported",
                converter.isDirectConversionSupportedFor(int.class, Integer.class));

        // Wrapper to primitive – should be supported (both become Integer.class)
        assertTrue("Integer -> int should be supported",
                converter.isDirectConversionSupportedFor(Integer.class, int.class));

        // Known conversion: String to Integer – should be supported by the library
        assertTrue("String -> Integer should be supported",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));

        // An obviously unsupported conversion – should return false
        assertFalse("Object -> Thread should NOT be supported",
                converter.isDirectConversionSupportedFor(Object.class, Thread.class));
    }
}
