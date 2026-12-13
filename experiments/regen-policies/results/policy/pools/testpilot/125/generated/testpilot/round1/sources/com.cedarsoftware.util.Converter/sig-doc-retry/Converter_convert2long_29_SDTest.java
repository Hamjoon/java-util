package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_29_SDTest {

    @Test
    public void testConvert2long() {
        // null should be converted to 0L
        assertEquals(0L, Converter.convert2long(null));

        // Integer conversion
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));

        // Long conversion
        assertEquals(1234567890123L, Converter.convert2long(Long.valueOf(1234567890123L)));

        // Double conversion – should truncate toward zero
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.14)));

        // String numeric conversion
        assertEquals(-7L, Converter.convert2long("-7"));

        // Boolean conversion – true => 1, false => 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Non‑numeric String should throw IllegalArgumentException
        try {
            Converter.convert2long("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
