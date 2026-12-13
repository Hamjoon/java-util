package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_26_SBTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull("Null input should produce null", Converter.convertToShort(null));

        // Numeric input (Integer) should be converted to Short preserving the value
        Short fromInt = Converter.convertToShort(123);
        assertEquals("Integer 123 should convert to Short 123", Short.valueOf((short) 123), fromInt);

        // Numeric input (Long) should be converted to Short with proper narrowing
        Short fromLong = Converter.convertToShort(32760L);
        assertEquals("Long 32760 should convert to Short 32760", Short.valueOf((short) 32760), fromLong);

        // String input that represents a valid short value (no surrounding whitespace)
        Short fromString = Converter.convertToShort("-45");
        assertEquals("String \"-45\" should convert to Short -45", Short.valueOf((short) -45), fromString);

        // String input that is out of Short range should cause an exception
        try {
            Converter.convertToShort("40000"); // exceeds Short.MAX_VALUE (32767)
            fail("Expected an exception when converting out‑of‑range value to Short");
        } catch (Exception e) {
            // Expected path – any exception type is acceptable for this test
            assertTrue("Exception should be a NumberFormatException or IllegalArgumentException",
                    e instanceof NumberFormatException || e instanceof IllegalArgumentException);
        }

        // Non‑numeric, non‑null input should also cause an exception
        try {
            Converter.convertToShort("not a number");
            fail("Expected an exception when converting a non‑numeric string to Short");
        } catch (Exception e) {
            assertTrue("Exception should be a NumberFormatException or IllegalArgumentException",
                    e instanceof NumberFormatException || e instanceof IllegalArgumentException);
        }
    }
}
