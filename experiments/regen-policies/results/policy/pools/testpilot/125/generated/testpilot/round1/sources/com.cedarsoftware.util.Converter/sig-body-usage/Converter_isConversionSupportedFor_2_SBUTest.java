package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_isConversionSupportedFor_2_SBUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // Positive case – a direct, well‑known conversion
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // Positive case – inheritance chain is considered (source subclass, target superclass)
        assertTrue("Integer → Number should be supported via inheritance",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // Negative case – a conversion that the library does not know how to perform
        assertFalse("String → Thread should NOT be supported",
                Converter.isConversionSupportedFor(String.class, Thread.class));
    }
}
