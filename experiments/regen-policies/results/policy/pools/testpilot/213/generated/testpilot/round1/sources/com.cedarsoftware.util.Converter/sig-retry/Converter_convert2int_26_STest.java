package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_26_STest {

    @Test
    public void testConvert2int() {
        // Direct integer
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));

        // Numeric string
        assertEquals(123, Converter.convert2int("123"));

        // Double value (truncates toward zero)
        assertEquals(3, Converter.convert2int(3.99));

        // Boolean true/false
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Null should be treated as zero
        assertEquals(0, Converter.convert2int(null));

        // Non‑numeric string should cause an IllegalArgumentException
        try {
            Converter.convert2int("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
