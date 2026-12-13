package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_26_STest {

    @Test
    public void testConvertToInteger_ValidValues() {
        // null should return null
        assertNull(Converter.convertToInteger(null));

        // Integer should be returned unchanged (same instance)
        Integer intVal = 42;
        assertSame(intVal, Converter.convertToInteger(intVal));

        // Long should be converted to Integer (value preserved)
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Numeric String should be parsed
        assertEquals(Integer.valueOf(456), Converter.convertToInteger("456"));

        // Boolean true/false should map to 1/0
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));

        // Double should be truncated to its integer part
        Double doubleVal = 7.89;
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(doubleVal));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToInteger_NonNumericStringThrows() {
        // Non‑numeric String should cause an IllegalArgumentException
        Converter.convertToInteger("not a number");
    }
}
