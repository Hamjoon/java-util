package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_29_STest {

    @Test
    public void testConvert2long() {
        // direct long
        assertEquals(123L, Converter.convert2long(123L));

        // primitive wrappers and numeric types
        assertEquals(123L, Converter.convert2long(Integer.valueOf(123)));
        assertEquals(123L, Converter.convert2long(Double.valueOf(123.0)));

        // numeric string
        assertEquals(456L, Converter.convert2long("456"));

        // boolean values
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // null should be treated as zero
        assertEquals(0L, Converter.convert2long(null));

        // non‑numeric string should throw IllegalArgumentException (as per current Converter implementation)
        try {
            Converter.convert2long("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
