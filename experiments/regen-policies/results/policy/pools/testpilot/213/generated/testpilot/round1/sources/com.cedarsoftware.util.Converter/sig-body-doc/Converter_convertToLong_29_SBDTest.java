package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_29_SBDTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToLong(null));

        // Integer to Long conversion
        Integer intVal = 123;
        Long expectedFromInt = 123L;
        assertEquals("Integer should be converted to Long", expectedFromInt, Converter.convertToLong(intVal));

        // Long to Long (identity)
        Long longVal = 456L;
        assertEquals("Long should be returned unchanged", longVal, Converter.convertToLong(longVal));

        // String numeric to Long conversion
        String numericString = "789";
        Long expectedFromString = 789L;
        assertEquals("Numeric String should be converted to Long", expectedFromString, Converter.convertToLong(numericString));

        // Double to Long conversion (truncates fractional part)
        Double doubleVal = 10.9;
        Long expectedFromDouble = 10L;
        assertEquals("Double should be converted to Long by truncation", expectedFromDouble, Converter.convertToLong(doubleVal));
    }
}
