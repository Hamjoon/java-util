package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_28_SBTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("convertToLong(null) should return null", Converter.convertToLong(null));

        // Long input should be returned unchanged (value equality)
        Long originalLong = 42L;
        assertEquals("convertToLong(Long) should return the same value", originalLong, Converter.convertToLong(originalLong));

        // Integer input should be converted to Long with same numeric value
        Integer intValue = 7;
        assertEquals("convertToLong(Integer) should convert to Long", Long.valueOf(7L), Converter.convertToLong(intValue));

        // String containing a valid number should be parsed to Long
        assertEquals("convertToLong(\"123\") should parse to 123L", Long.valueOf(123L), Converter.convertToLong("123"));

        // String with surrounding whitespace is NOT accepted by the current implementation,
        // so we expect an exception.
        try {
            Converter.convertToLong(" 456 ");
            fail("Expected an exception when converting a whitespace‑padded numeric string to Long");
        } catch (Exception ignored) {
            // Expected path – the converter should reject non‑trimmed input
        }

        // Invalid numeric string should result in an exception (any RuntimeException is acceptable)
        try {
            Converter.convertToLong("not-a-number");
            fail("Expected an exception when converting a non‑numeric string to Long");
        } catch (Exception ignored) {
            // Expected path – the converter should reject non‑numeric input
        }
    }
}
