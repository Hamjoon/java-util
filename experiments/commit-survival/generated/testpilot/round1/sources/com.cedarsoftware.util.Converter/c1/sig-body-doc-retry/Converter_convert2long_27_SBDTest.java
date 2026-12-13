package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_27_SBDTest {

    @Test
    public void testConvert2long() {
        // null should return 0L
        assertEquals(0L, Converter.convert2long(null));

        // numeric types
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));
        assertEquals(1234567890123L, Converter.convert2long(Long.valueOf(1234567890123L)));
        assertEquals(45L, Converter.convert2long(Double.valueOf(45.9)));

        // String that can be parsed as a number
        assertEquals(777L, Converter.convert2long("777"));

        // Boolean values
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Non‑numeric String should cause an IllegalArgumentException (as per current Converter implementation)
        try {
            Converter.convert2long("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected outcome
        }
    }
}
