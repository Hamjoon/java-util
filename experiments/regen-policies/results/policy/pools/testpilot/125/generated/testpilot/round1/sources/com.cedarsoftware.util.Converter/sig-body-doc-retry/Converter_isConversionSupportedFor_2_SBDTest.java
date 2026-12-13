package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // direct primitive‑wrapper conversions
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        // supported conversion (String → java.util.Date is supported by the library)
        assertTrue("String → java.util.Date should be supported",
                Converter.isConversionSupportedFor(String.class, java.util.Date.class));

        // inheritance: source is a subclass of target
        assertTrue("Integer → Number (subclass → superclass) should be supported",
                Converter.isConversionSupportedFor(Integer.class, Number.class));
        // reverse inheritance is not a conversion
        assertFalse("Number → Integer (superclass → subclass) should NOT be supported",
                Converter.isConversionSupportedFor(Number.class, Integer.class));

        // array‑to‑array where component conversion is supported
        assertTrue("String[] → Integer[] should be supported (array + component conversion)",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // array‑to‑array where component conversion is supported (String → Date is supported)
        assertTrue("String[] → java.util.Date[] should be supported (array + component conversion)",
                Converter.isConversionSupportedFor(String[].class, java.util.Date[].class));
    }
}
