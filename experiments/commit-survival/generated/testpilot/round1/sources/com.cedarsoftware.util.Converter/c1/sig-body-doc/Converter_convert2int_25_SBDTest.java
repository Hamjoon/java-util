package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converter_convert2int_25_SBDTest {

    @Test
    public void testConvert2int() {
        // Null input should yield 0
        assertEquals(0, Converter.convert2int(null));

        // Direct integer conversion
        assertEquals(7, Converter.convert2int(Integer.valueOf(7)));

        // Numeric string conversion (including negative numbers)
        assertEquals(-15, Converter.convert2int("-15"));

        // Floating‑point numbers are truncated toward zero
        assertEquals(3, Converter.convert2int(Double.valueOf(3.9)));
        assertEquals(-4, Converter.convert2int(Float.valueOf(-4.2f)));

        // Boolean values: true → 1, false → 0
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // Non‑numeric string should cause a conversion exception
        try {
            Converter.convert2int("not-a-number");
            fail("Expected an exception when converting a non‑numeric string to int");
        } catch (Exception e) {
            // Verify that the exception message indicates a conversion problem
            assertThat(e.getMessage(), Matchers.containsString("cannot convert"));
        }
    }
}
