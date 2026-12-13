package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_28_SBDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Integer input should be returned unchanged (value equality)
        Integer intVal = 42;
        assertEquals(intVal, Converter.convertToInteger(intVal));

        // Long input should be converted to Integer (truncating if necessary)
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double input should be converted to Integer (fractional part discarded)
        Double doubleVal = 45.67;
        assertEquals(Integer.valueOf(45), Converter.convertToInteger(doubleVal));

        // String containing a valid integer representation should be parsed
        assertEquals(Integer.valueOf(-99), Converter.convertToInteger("-99"));

        // String that cannot be parsed as an integer should return null
        assertNull(Converter.convertToInteger("not-a-number"));
    }
}
