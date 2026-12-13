package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;
import java.util.List;

/**
 * Tests for {@link Converter#isSimpleTypeConversionSupported(Class, Class)}.
 */
public class Converter_isSimpleTypeConversionSupported_4_SBUTest {

    @Test
    public void testIsSimpleTypeConversionSupported() {
        // Positive cases – conversions that the library treats as “simple”
        assertTrue("String → Integer should be supported",
                Converter.isSimpleTypeConversionSupported(String.class, Integer.class));
        assertTrue("Integer → String should be supported",
                Converter.isSimpleTypeConversionSupported(Integer.class, String.class));
        assertTrue("Date → Long (epoch millis) should be supported",
                Converter.isSimpleTypeConversionSupported(Date.class, Long.class));

        // Negative cases – conversions that are not considered simple
        assertFalse("String → List should NOT be supported",
                Converter.isSimpleTypeConversionSupported(String.class, List.class));
        assertFalse("Object → String should NOT be supported (no simple conversion)",
                Converter.isSimpleTypeConversionSupported(Object.class, String.class));
    }
}
