package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isDirectConversionSupportedFor_5_SBDTest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        Converter converter = new Converter();

        // Positive cases – known direct conversions
        assertTrue("String → Integer should be directly supported",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));

        // Primitive source should be normalized to its wrapper and still be supported
        assertTrue("int (primitive) → Integer should be directly supported after normalization",
                converter.isDirectConversionSupportedFor(int.class, Integer.class));

        // Negative case – conversion not present in the conversion tables
        assertFalse("String → java.util.Date should NOT be directly supported",
                converter.isDirectConversionSupportedFor(String.class, java.util.Date.class));
    }
}
