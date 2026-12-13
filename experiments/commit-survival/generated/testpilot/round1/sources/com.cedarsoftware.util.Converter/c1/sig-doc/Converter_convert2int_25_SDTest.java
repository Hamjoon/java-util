package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_25_SDTest {

    @Test
    public void testConvert2int() {
        // null should return 0
        assertEquals(0, Converter.convert2int(null));

        // Integer value
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // Long value (should be narrowed correctly)
        assertEquals(123, Converter.convert2int(Long.valueOf(123L)));

        // Double value (fractional part is truncated)
        assertEquals(5, Converter.convert2int(Double.valueOf(5.9)));

        // Numeric String (including negative)
        assertEquals(-7, Converter.convert2int("-7"));

        // Boolean true -> 1, false -> 0
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convert2int("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
