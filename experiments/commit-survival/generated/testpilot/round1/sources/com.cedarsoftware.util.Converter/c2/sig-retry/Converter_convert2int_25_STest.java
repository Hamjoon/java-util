package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2int_25_STest {

    @Test
    public void testConvert2int() {
        // null should be converted to the default int value (0)
        assertEquals(0, Converter.convert2int(null));

        // Direct integer instance
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // Numeric string
        assertEquals(123, Converter.convert2int("123"));

        // Non‑numeric string – conversion throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class,
                () -> Converter.convert2int("abc"));

        // Boolean values – true => 1, false => 0
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Floating point numbers are truncated toward zero
        assertEquals(5, Converter.convert2int(5.9));
        assertEquals(-3, Converter.convert2int(-3.7));

        // Objects that provide a numeric string via toString()
        Object numericStringObj = new Object() {
            @Override public String toString() { return "77"; }
        };
        assertEquals(77, Converter.convert2int(numericStringObj));
    }
}
