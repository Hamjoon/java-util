package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Positive cases – conversions that the library is known to support
        assertTrue("Integer -> String should be supported",
                Converter.isConversionSupportedFor(Integer.class, String.class));

        assertTrue("String -> Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        assertTrue("Double (subclass of Number) -> String should be supported via inheritance",
                Converter.isConversionSupportedFor(Double.class, String.class));

        assertTrue("Integer -> CharSequence (String implements CharSequence) should be supported",
                Converter.isConversionSupportedFor(Integer.class, CharSequence.class));

        // Negative case – conversion that is not defined
        assertFalse("Object -> Integer should NOT be supported",
                Converter.isConversionSupportedFor(Object.class, Integer.class));

        // Edge case – same source and target (trivially supported)
        assertTrue("String -> String should be supported",
                Converter.isConversionSupportedFor(String.class, String.class));
    }
}
