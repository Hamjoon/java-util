package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_SBTest {

    private final Converter converter = new Converter();

    @Test
    public void testIsDirectConversionSupportedFor() {
        // Direct conversion that is known to be supported (String -> Integer)
        assertTrue("String to Integer should be supported",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));

        // Direct conversion that is NOT supported (String -> Thread)
        assertFalse("String to Thread should NOT be supported",
                converter.isDirectConversionSupportedFor(String.class, Thread.class));

        // Primitive to wrapper conversion should be treated as the same type after normalization
        assertTrue("int (primitive) to Integer (wrapper) should be supported",
                converter.isDirectConversionSupportedFor(int.class, Integer.class));

        // Wrapper to primitive conversion should also be supported (Integer -> int)
        assertTrue("Integer (wrapper) to int (primitive) should be supported",
                converter.isDirectConversionSupportedFor(Integer.class, int.class));

        // Same type conversion (e.g., Double to Double) should be supported
        assertTrue("Double to Double should be supported",
                converter.isDirectConversionSupportedFor(Double.class, Double.class));
    }
}
