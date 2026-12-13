package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_27_STest {

    @Test
    public void testConvert2int() {
        // Numeric types
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(42, Converter.convert2int(Long.valueOf(42L)));
        assertEquals(42, Converter.convert2int(Double.valueOf(42.9)));

        // Boolean values
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // String representations of numbers
        assertEquals(123, Converter.convert2int("123"));
        assertEquals(-7, Converter.convert2int("-7"));

        // Null handling – should return 0 according to the library contract
        assertEquals(0, Converter.convert2int(null));

        // Non‑numeric string should cause an IllegalArgumentException
        try {
            Converter.convert2int("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
