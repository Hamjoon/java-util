package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion that the library knows about
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Inherited conversion: java.sql.Timestamp extends java.util.Date.
        //    The library supports Date → String, so Timestamp → String should be true.
        assertTrue("Timestamp → String should be supported via inheritance",
                converter.isConversionSupportedFor(java.sql.Timestamp.class, String.class));

        // 3. Array‑to‑array conversion where the component conversion is supported
        assertTrue("String[] → Integer[] should be supported (array + component conversion)",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 4. Array‑to‑array conversion where the component conversion is NOT supported
        assertFalse("String[] → Thread[] should NOT be supported (component conversion missing)",
                converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 5. Completely unsupported conversion
        assertFalse("String → Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
