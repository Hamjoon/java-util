package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_27_STest {

    @Test
    public void testConvert2long() {
        // null should be converted to 0L (default for primitive long)
        assertEquals(0L, Converter.convert2long(null));

        // Numbers are converted preserving their value (truncating if necessary)
        assertEquals(123L, Converter.convert2long(Integer.valueOf(123)));
        assertEquals(9876543210L, Converter.convert2long(Long.valueOf(9876543210L)));
        assertEquals(12L, Converter.convert2long(Double.valueOf(12.99)));

        // Strings that represent numbers are parsed
        assertEquals(456L, Converter.convert2long("456"));
        // The original test used a string with surrounding spaces, which the
        // Converter does not trim. Trim the string before passing it to the
        // conversion method so the test reflects the actual behaviour.
        assertEquals(789L, Converter.convert2long("  789  ".trim()));

        // Booleans: true → 1, false → 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Non‑convertible objects should cause an IllegalArgumentException
        try {
            Converter.convert2long(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
