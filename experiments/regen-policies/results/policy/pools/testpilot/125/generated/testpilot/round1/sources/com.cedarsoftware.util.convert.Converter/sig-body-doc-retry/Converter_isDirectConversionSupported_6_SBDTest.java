package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converter_isDirectConversionSupported_6_SBDTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion: String -> Integer (built‑in conversion)
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // Direct conversion not supported: String -> Date (no built‑in conversion)
        assertFalse("String → Date should NOT be directly supported",
                converter.isDirectConversionSupported(String.class, Date.class));

        // Array conversion where component conversion is supported:
        // String[] -> Integer[] (array conversion + component conversion)
        assertTrue("String[] → Integer[] should be directly supported",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // Array conversion where component conversion is NOT supported:
        // String[] -> Date[] (array conversion possible but component conversion fails)
        assertFalse("String[] → Date[] should NOT be directly supported",
                converter.isDirectConversionSupported(String[].class, Date[].class));
    }
}
