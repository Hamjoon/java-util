package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToFloat_30_SDTest {

    @Test
    public void testConvertToFloat() {
        // null input should return null
        assertNull("convertToFloat(null) should return null", Converter.convertToFloat(null));

        // Integer to Float
        Integer intVal = 42;
        Float intResult = Converter.convertToFloat(intVal);
        assertNotNull("Result of converting Integer should not be null", intResult);
        assertEquals("Integer 42 should convert to Float 42.0f", 42.0f, intResult, 0.0f);

        // Double to Float (truncation/round‑off is handled by Float conversion)
        Double doubleVal = 3.14159;
        Float doubleResult = Converter.convertToFloat(doubleVal);
        assertNotNull("Result of converting Double should not be null", doubleResult);
        assertEquals("Double 3.14159 should convert to Float 3.14159f", 3.14159f, doubleResult, 0.0f);

        // String containing a valid floating‑point number
        String strVal = "2.71828";
        Float strResult = Converter.convertToFloat(strVal);
        assertNotNull("Result of converting numeric String should not be null", strResult);
        assertEquals("String \"2.71828\" should convert to Float 2.71828f", 2.71828f, strResult, 0.0f);

        // String that cannot be parsed should throw a NumberFormatException (wrapped in IllegalArgumentException)
        String badStr = "not-a-number";
        try {
            Converter.convertToFloat(badStr);
            fail("Converting a non‑numeric String should throw an exception");
        } catch (Exception e) {
            // The exact exception type may vary between implementations; we only require that an exception is thrown.
            assertTrue("Exception should be IllegalArgumentException or NumberFormatException",
                    e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
