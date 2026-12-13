package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_7_SDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion (String -> Integer) – should be supported
        assertTrue("String to Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Inherited conversion (Integer -> Number) – should be supported via inheritance chain
        assertTrue("Integer to Number should be supported via inheritance",
                converter.isConversionSupportedFor(Integer.class, Number.class));

        // 3. Array conversion with supported component types (String[] -> Integer[])
        assertTrue("String[] to Integer[] should be supported (array + component conversion)",
                converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 4. Array conversion where component conversion is NOT supported (String[] -> Thread[])
        assertFalse("String[] to Thread[] should NOT be supported (component conversion missing)",
                converter.isConversionSupportedFor(String[].class, Thread[].class));

        // 5. Completely unsupported conversion (String -> Thread)
        assertFalse("String to Thread should NOT be supported",
                converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
