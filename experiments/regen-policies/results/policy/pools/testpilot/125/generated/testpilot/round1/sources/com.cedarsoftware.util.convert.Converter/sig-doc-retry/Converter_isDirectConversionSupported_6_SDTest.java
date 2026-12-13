package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupported_6_SDTest {

    @Test
    public void testIsDirectConversionSupported() {
        // The Converter class requires a ConverterOptions instance for construction.
        Converter converter = new Converter(new ConverterOptions());

        // 1. Direct conversion between simple, supported types (String → Integer)
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupported(String.class, Integer.class));

        // 2. Direct conversion between identical types (Integer → Integer)
        assertTrue("Identical types should be directly supported",
                converter.isDirectConversionSupported(Integer.class, Integer.class));

        // 3. No direct conversion for unrelated types (Object → Integer)
        assertFalse("Object → Integer should NOT be directly supported",
                converter.isDirectConversionSupported(Object.class, Integer.class));

        // 4. Direct array conversion when component conversion is supported (String[] → Integer[])
        assertTrue("String[] → Integer[] should be directly supported because component conversion is supported",
                converter.isDirectConversionSupported(String[].class, Integer[].class));

        // 5. Direct array conversion when component conversion is NOT supported (String[] → Thread[])
        assertFalse("String[] → Thread[] should NOT be directly supported because Thread conversion is not supported",
                converter.isDirectConversionSupported(String[].class, Thread[].class));

        // 6. Direct conversion for primitive wrapper to primitive (Integer → int)
        assertTrue("Integer → int should be directly supported",
                converter.isDirectConversionSupported(Integer.class, int.class));

        // 7. Direct conversion for primitive to wrapper (int → Integer)
        assertTrue("int → Integer should be directly supported",
                converter.isDirectConversionSupported(int.class, Integer.class));
    }
}
