package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_28_STest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull(Converter.convertToInteger(null));

        // Integer input should be returned unchanged
        Integer intVal = 42;
        assertEquals(intVal, Converter.convertToInteger(intVal));

        // Long input should be converted (truncated if necessary)
        Long longVal = 123L;
        assertEquals(Integer.valueOf(123), Converter.convertToInteger(longVal));

        // Double input should be truncated toward zero
        Double doubleVal = 3.99;
        assertEquals(Integer.valueOf(3), Converter.convertToInteger(doubleVal));

        // String containing a valid integer
        String numericString = "56";
        assertEquals(Integer.valueOf(56), Converter.convertToInteger(numericString));

        // String containing a floating‑point number – should be parsed and truncated
        String floatString = "7.8";
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(floatString));

        // Boolean true should be interpreted as 1, false as 0
        assertEquals(Integer.valueOf(1), Converter.convertToInteger(Boolean.TRUE));
        assertEquals(Integer.valueOf(0), Converter.convertToInteger(Boolean.FALSE));

        // Non‑numeric string should cause an IllegalArgumentException (as per current Converter implementation)
        try {
            Converter.convertToInteger("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // An object that cannot be converted (e.g., a generic Object) should also throw IllegalArgumentException
        try {
            Converter.convertToInteger(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
