package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // Direct conversion (non‑array) – should be supported
        assertTrue("Integer → String conversion should be supported",
                converter.isConversionSupportedFor(Integer.class, String.class));

        // Array‑to‑array where component conversion is supported (String → Integer)
        assertTrue("String[] → Integer[] conversion should be supported",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // Array‑to‑array where target component type is Object – always supported per implementation
        assertTrue("String[] → Object[] conversion should be supported (target component is Object)",
                converter.isConversionSupportedFor(String[].class, Object[].class));

        // Array‑to‑array where component conversion is NOT supported (String → java.util.Date)
        assertFalse("String[] → Date[] conversion should NOT be supported",
                converter.isConversionSupportedFor(String[].class, java.util.Date[].class));
    }
}
