package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_26_SBTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Direct Integer should be returned unchanged
        Integer intVal = 42;
        assertEquals(intVal, Converter.convertToInteger(intVal));

        // Long should be converted to Integer (truncating if necessary)
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double should be converted by truncating the fractional part
        Double doubleVal = 3.9;
        assertEquals(Integer.valueOf(3), Converter.convertToInteger(doubleVal));

        // String containing a valid integer representation should be parsed
        assertEquals(Integer.valueOf(56), Converter.convertToInteger("56"));
        // String with surrounding whitespace should also be parsed
        assertEquals(Integer.valueOf(78), Converter.convertToInteger("  78  "));

        // Non‑numeric String should result in null (conversion fails)
        assertNull(Converter.convertToInteger("abc"));

        // Boolean true/false are converted to 1/0 respectively
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));
    }
}
