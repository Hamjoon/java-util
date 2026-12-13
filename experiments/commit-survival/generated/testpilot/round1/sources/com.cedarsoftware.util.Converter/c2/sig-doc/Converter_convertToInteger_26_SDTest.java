package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_26_SDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Integer input should be returned unchanged
        Integer intVal = 7;
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(intVal));

        // Long input should be converted via intValue()
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double input should be truncated (intValue semantics)
        Double doubleVal = 12.9;
        assertEquals(Integer.valueOf(12), Converter.convertToInteger(doubleVal));

        // String containing a number (with surrounding whitespace) should be parsed
        String strVal = "  42 ";
        assertEquals(Integer.valueOf(42), Converter.convertToInteger(strVal));

        // Boolean true should become 1, false should become 0
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));

        // Non‑numeric String should cause an IllegalArgumentException
        try {
            Converter.convertToInteger("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
