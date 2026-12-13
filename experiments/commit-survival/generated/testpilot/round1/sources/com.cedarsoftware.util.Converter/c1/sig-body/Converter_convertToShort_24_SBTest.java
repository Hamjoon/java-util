package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_SBTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // Short input should be returned unchanged
        Short shortVal = 7;
        assertEquals(shortVal, Converter.convertToShort(shortVal));

        // Integer input should be converted to Short via narrowing conversion
        Integer intVal = 12345;
        assertEquals(Short.valueOf(intVal.shortValue()), Converter.convertToShort(intVal));

        // String containing a valid number should be parsed to Short
        assertEquals(Short.valueOf((short) 321), Converter.convertToShort("321"));

        // Double input should be converted by truncating the fractional part
        Double doubleVal = 12.9;
        assertEquals(Short.valueOf(doubleVal.shortValue()), Converter.convertToShort(doubleVal));

        // Invalid numeric string should cause an exception (IllegalArgumentException or NumberFormatException)
        try {
            Converter.convertToShort("not-a-number");
            fail("Expected an exception for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
