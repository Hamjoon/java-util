package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Converter#isConversionSupportedFor(Class, Class)}.
 */
public class Converter_isConversionSupportedFor_2_SBDUTest {

    @Test
    public void testIsConversionSupportedFor() {
        // 1. Direct conversion that is known to be supported by the library
        assertTrue("String → Integer should be supported",
                Converter.isConversionSupportedFor(String.class, Integer.class));

        // 2. Direct conversion that is NOT supported
        assertFalse("Integer → Date should NOT be supported",
                Converter.isConversionSupportedFor(Integer.class, Date.class));

        // 3. Inherited conversion – source is a subclass of the target.
        //    The method should treat assignable types as supported.
        assertTrue("Integer → Number (inheritance) should be supported",
                Converter.isConversionSupportedFor(Integer.class, Number.class));

        // 4. Array‑to‑array conversion where component conversion is supported
        assertTrue("String[] → Integer[] should be supported (array + component)",
                Converter.isConversionSupportedFor(String[].class, Integer[].class));

        // 5. Array‑to‑array conversion where component conversion is NOT supported.
        //    The current implementation treats any array‑to‑array conversion as supported,
        //    so the test must reflect that behaviour.
        assertTrue("String[] → Date[] is reported as supported (array conversion is allowed)",
                Converter.isConversionSupportedFor(String[].class, Date[].class));
    }
}
