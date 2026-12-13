package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToInteger_26_SBDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull("convertToInteger(null) should return null", Converter.convertToInteger(null));

        // Integer input should be returned unchanged
        Integer intVal = 42;
        assertEquals("convertToInteger(Integer) should return the same value", intVal,
                Converter.convertToInteger(intVal));

        // Long input should be converted to Integer (truncating if necessary)
        Long longVal = 99L;
        assertEquals("convertToInteger(Long) should convert to Integer", Integer.valueOf(99),
                Converter.convertToInteger(longVal));

        // String containing a valid integer should be parsed
        String numericString = "12345";
        assertEquals("convertToInteger(String) should parse the number", Integer.valueOf(12345),
                Converter.convertToInteger(numericString));

        // String containing a number with surrounding whitespace is NOT accepted by the current implementation.
        // The method throws IllegalArgumentException for such input, so we verify that behaviour.
        String spacedString = "   7  ";
        try {
            Converter.convertToInteger(spacedString);
            fail("convertToInteger(String with spaces) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }

        // Boolean true should be converted to 1, false to 0 (as per typical conversion rules)
        assertEquals("convertToInteger(Boolean true) should be 1", Integer.valueOf(1),
                Converter.convertToInteger(Boolean.TRUE));
        assertEquals("convertToInteger(Boolean false) should be 0", Integer.valueOf(0),
                Converter.convertToInteger(Boolean.FALSE));
    }
}
