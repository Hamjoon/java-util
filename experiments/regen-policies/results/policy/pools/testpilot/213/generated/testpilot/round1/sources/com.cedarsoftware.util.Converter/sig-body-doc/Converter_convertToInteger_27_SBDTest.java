package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_27_SBDTest {

    @Test
    public void testConvertToInteger() {
        // Null input should return null
        assertNull("Null input must return null", Converter.convertToInteger(null));

        // Integer input should be returned unchanged
        Integer intValue = 42;
        assertEquals("Integer input should be returned unchanged", intValue, Converter.convertToInteger(intValue));

        // Long input within Integer range should be converted correctly
        Long longValue = 123L;
        assertEquals("Long input within Integer range should be converted", Integer.valueOf(123), Converter.convertToInteger(longValue));

        // String containing a valid integer should be parsed correctly
        String numericString = "456";
        assertEquals("Numeric string should be parsed to Integer", Integer.valueOf(456), Converter.convertToInteger(numericString));
    }
}
