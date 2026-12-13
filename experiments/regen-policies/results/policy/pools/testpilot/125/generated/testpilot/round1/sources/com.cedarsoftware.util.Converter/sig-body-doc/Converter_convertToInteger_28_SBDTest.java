package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_28_SBDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Integer input should be returned unchanged (same instance)
        Integer intVal = 42;
        assertSame(intVal, Converter.convertToInteger(intVal));

        // Long input should be converted to Integer (truncating if necessary)
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double input should be converted to Integer (fractional part discarded)
        Double doubleVal = 45.67;
        assertEquals(Integer.valueOf(45), Converter.convertToInteger(doubleVal));

        // String containing a valid integer representation should be parsed
        assertEquals(Integer.valueOf(-99), Converter.convertToInteger("-99"));

        // String that cannot be parsed as an integer should cause NumberFormatException
        try {
            Converter.convertToInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof NumberFormatException);
        }
    }
}
