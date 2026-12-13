package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_27_STest {

    @Test
    public void testConvertToInteger() {
        // null should return null
        assertNull(Converter.convertToInteger(null));

        // Integer instance should be returned unchanged
        Integer intVal = 42;
        assertEquals(intVal, Converter.convertToInteger(intVal));

        // Long should be converted via intValue()
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double should be truncated (intValue)
        Double doubleVal = 45.67;
        assertEquals(Integer.valueOf(45), Converter.convertToInteger(doubleVal));

        // String containing a valid integer
        assertEquals(Integer.valueOf(99), Converter.convertToInteger("99"));
        // String with surrounding whitespace
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(" 7 "));

        // Boolean true/false conversion
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));

        // Invalid numeric string should cause NumberFormatException
        try {
            Converter.convertToInteger("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
