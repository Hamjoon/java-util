package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_26_SDTest {

    @Test
    public void testConvert2int() {
        // null should return 0
        assertEquals(0, Converter.convert2int(null));

        // direct numeric types
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(123, Converter.convert2int(Long.valueOf(123L)));
        assertEquals(5, Converter.convert2int(Double.valueOf(5.7)));

        // numeric strings
        assertEquals(-10, Converter.convert2int("-10"));
        assertEquals(0, Converter.convert2int("0"));
        assertEquals(999, Converter.convert2int("999"));

        // booleans (true → 1, false → 0) – this is the typical conversion used by Cedar's Converter
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // non‑numeric string should cause an IllegalArgumentException
        try {
            Converter.convert2int("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
