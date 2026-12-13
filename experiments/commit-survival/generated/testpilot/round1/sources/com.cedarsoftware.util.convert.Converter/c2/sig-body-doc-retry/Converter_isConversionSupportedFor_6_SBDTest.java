package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_6_SBDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // The Converter class requires a ConverterOptions instance for construction.
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        // direct conversion that is known to be supported by the library
        assertTrue("String → Integer should be supported",
                converter.isConversionSupportedFor(String.class, Integer.class));

        // primitive type should be converted to its wrapper before lookup
        assertTrue("int → Integer (primitive to wrapper) should be supported",
                converter.isConversionSupportedFor(int.class, Integer.class));

        // identity conversion (same source and target) should be reported as supported
        assertTrue("Integer → Integer (identity) should be supported",
                converter.isConversionSupportedFor(Integer.class, Integer.class));

        // a conversion that is not defined in the default conversion tables
        assertFalse("String → Date should NOT be supported",
                converter.isConversionSupportedFor(String.class, Date.class));
    }
}
