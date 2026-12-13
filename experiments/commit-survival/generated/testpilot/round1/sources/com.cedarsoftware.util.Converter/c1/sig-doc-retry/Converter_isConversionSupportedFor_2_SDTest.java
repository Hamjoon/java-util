package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.UUID;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_2_SDTest {

    @Test
    public void testIsConversionSupportedFor() {
        // direct conversion that the library knows about
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // conversion that is now supported in the library (String → UUID)
        assertTrue("String → UUID should be supported",
                Converter.isConversionSupportedFor(String.class, UUID.class));

        // inheritance – source is a subclass of the target
        assertTrue("Integer → Number (subclass → superclass) should be supported",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // inheritance – source is a superclass of the target (conversion exists via Number → Integer)
        assertTrue("Number → Integer (superclass → subclass) should be supported",
                Converter.isConversionSupportedFor(Number.class, Integer.class));

        // primitive ↔ wrapper conversions are handled by the default converters
        assertTrue("int → Integer should be supported",
                Converter.isConversionSupportedFor(int.class, Integer.class));
        assertTrue("Integer → int should be supported",
                Converter.isConversionSupportedFor(Integer.class, int.class));
    }
}
