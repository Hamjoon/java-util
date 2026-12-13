package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_6_SUTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // Positive cases – direct conversions that are registered in the default Converter
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));
        assertTrue("String → Long should be directly supported",
                converter.isDirectConversionSupported(String.class, Long.class));
        assertTrue("Integer → String should be directly supported",
                converter.isDirectConversionSupported(Integer.class, String.class));

        // Negative cases – inheritance should NOT be considered for direct conversion
        // Number is a superclass of Integer, but direct conversion is not registered
        assertFalse("Number → Integer should NOT be directly supported",
                converter.isDirectConversionSupported(Number.class, Integer.class));
        // Likewise, Integer → Number should be false
        assertFalse("Integer → Number should NOT be directly supported",
                converter.isDirectConversionSupported(Integer.class, Number.class));

        // Unrelated types – no direct conversion registered
        assertFalse("String → java.util.Date should NOT be directly supported",
                converter.isDirectConversionSupported(String.class, java.util.Date.class));
        assertFalse("java.util.Date → String should NOT be directly supported",
                converter.isDirectConversionSupported(java.util.Date.class, String.class));

        // Null arguments – the method should safely return false (no NPE)
        assertFalse("null source should NOT be directly supported",
                converter.isDirectConversionSupported(null, Integer.class));
        assertFalse("null target should NOT be directly supported",
                converter.isDirectConversionSupported(String.class, null));
        assertFalse("both null should NOT be directly supported",
                converter.isDirectConversionSupported(null, null));
    }
}
