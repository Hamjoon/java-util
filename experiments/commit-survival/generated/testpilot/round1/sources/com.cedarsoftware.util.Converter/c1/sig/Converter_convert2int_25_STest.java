package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_25_STest {

    @Test
    public void testConvert2int() {
        // Integer input
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // String numeric input
        assertEquals(123, Converter.convert2int("123"));

        // Double input – should truncate toward zero
        assertEquals(5, Converter.convert2int(Double.valueOf(5.9)));

        // Boolean inputs
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Null input – defined to return 0
        assertEquals(0, Converter.convert2int(null));

        // Non‑convertible type should throw IllegalArgumentException
        try {
            Converter.convert2int(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
