package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Converter_isDirectConversionSupported_6_SBDUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // 1. Direct conversion that is built‑in (String → Integer)
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // 2. Inheritance is NOT considered for direct conversion (Number → Integer)
        assertFalse("Number → Integer should NOT be directly supported (no inheritance lookup)",
                converter.isDirectConversionSupported(Number.class, Integer.class));

        // 3. Array‑to‑array conversion where component conversion is supported
        assertTrue("String[] → Integer[] should be directly supported because String → Integer is",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // 4. Array‑to‑array conversion where component conversion is NOT supported
        assertFalse("String[] → Date[] should NOT be directly supported because String → Date is not",
                converter.isDirectConversionSupported(String[].class, Date[].class));
    }
}
