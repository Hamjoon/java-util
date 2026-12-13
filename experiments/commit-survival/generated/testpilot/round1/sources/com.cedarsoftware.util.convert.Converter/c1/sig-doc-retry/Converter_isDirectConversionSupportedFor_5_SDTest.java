package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Converter#isDirectConversionSupportedFor(Class, Class)}.
 */
public class Converter_isDirectConversionSupportedFor_5_SDTest {

    @Test
    public void testIsDirectConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance; use the default options.
        Converter converter = new Converter(new ConverterOptions());

        // Positive cases – conversions that the Cedar Converter supports directly
        assertTrue("Integer → String should be supported",
                converter.isDirectConversionSupportedFor(Integer.class, String.class));
        assertTrue("String → Integer should be supported",
                converter.isDirectConversionSupportedFor(String.class, Integer.class));
        assertTrue("int (primitive) → Integer should be supported",
                converter.isDirectConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int (primitive) should be supported",
                converter.isDirectConversionSupportedFor(Integer.class, int.class));
        assertTrue("Boolean → String should be supported",
                converter.isDirectConversionSupportedFor(Boolean.class, String.class));
        assertTrue("String → Boolean should be supported",
                converter.isDirectConversionSupportedFor(String.class, Boolean.class));

        // Negative cases – conversions that are NOT supported directly
        assertFalse("String → Date should NOT be supported directly",
                converter.isDirectConversionSupportedFor(String.class, Date.class));
        assertFalse("Object → String should NOT be supported directly",
                converter.isDirectConversionSupportedFor(Object.class, String.class));
        assertFalse("Date → Integer should NOT be supported directly",
                converter.isDirectConversionSupportedFor(Date.class, Integer.class));
    }
}
