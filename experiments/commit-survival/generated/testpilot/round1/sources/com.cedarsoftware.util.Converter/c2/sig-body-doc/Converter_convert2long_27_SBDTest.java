package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_27_SBDTest {

    @Test
    public void testConvert2long() {
        // null should return 0
        assertEquals(0L, Converter.convert2long(null));

        // Integer conversion
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));

        // Long conversion
        long longValue = 1234567890123L;
        assertEquals(longValue, Converter.convert2long(Long.valueOf(longValue)));

        // Double conversion (truncates toward zero)
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.14)));

        // String numeric conversion
        assertEquals(99L, Converter.convert2long("99"));

        // Non‑numeric String should cause an exception
        try {
            Converter.convert2long("not a number");
            fail("Expected an exception when converting a non‑numeric string to long");
        } catch (Exception e) {
            // Expected path – any exception indicates the conversion failed as intended
        }
    }
}
