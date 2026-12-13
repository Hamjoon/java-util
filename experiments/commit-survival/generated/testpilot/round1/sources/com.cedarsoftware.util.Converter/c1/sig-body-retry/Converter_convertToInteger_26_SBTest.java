package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_26_SBTest {

    @Test
    public void testConvertToIntegerValidValues() {
        // null input should return null
        assertNull("null input should produce null", Converter.convertToInteger(null));

        // Integer input should be returned unchanged
        Integer intVal = 42;
        assertEquals("Integer input should be unchanged", intVal, Converter.convertToInteger(intVal));

        // Long input should be converted to Integer (truncating if necessary)
        Long longVal = 123L;
        assertEquals("Long input should be converted to Integer", Integer.valueOf(123), Converter.convertToInteger(longVal));

        // String containing a valid integer should be parsed
        String numericString = "256";
        assertEquals("Numeric string should be parsed to Integer", Integer.valueOf(256), Converter.convertToInteger(numericString));

        // Double input should be converted by truncating the fractional part
        Double doubleVal = 7.89;
        assertEquals("Double input should be truncated to Integer", Integer.valueOf(7), Converter.convertToInteger(doubleVal));

        // Boolean true should be converted to 1, false to 0 (as per typical conversion rules)
        assertEquals("Boolean true should become 1", Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals("Boolean false should become 0", Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvertToIntegerNonNumericStringThrows() {
        // String containing a non‑numeric value should throw IllegalArgumentException
        String nonNumeric = "abc";
        Converter.convertToInteger(nonNumeric);
    }
}
