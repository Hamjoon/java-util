package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToLong_29_SBTest {

    @Test
    public void testConvertToLong() {
        // null input should return null
        assertNull("convertToLong(null) should return null", Converter.convertToLong(null));

        // Long input should be returned unchanged
        Long originalLong = 9876543210L;
        assertEquals("convertToLong(Long) should return the same value", originalLong,
                Converter.convertToLong(originalLong));

        // Integer input should be converted to Long
        Integer intValue = 42;
        assertEquals("convertToLong(Integer) should convert to Long", Long.valueOf(42L),
                Converter.convertToLong(intValue));

        // Double input should be converted by truncating the fractional part
        Double doubleValue = 12.99;
        assertEquals("convertToLong(Double) should truncate fractional part", Long.valueOf(12L),
                Converter.convertToLong(doubleValue));

        // Numeric string should be parsed as Long
        String numericString = "123456";
        assertEquals("convertToLong(String numeric) should parse the number", Long.valueOf(123456L),
                Converter.convertToLong(numericString));

        // Non‑numeric string should cause a conversion exception
        String nonNumeric = "not_a_number";
        try {
            Converter.convertToLong(nonNumeric);
            fail("convertToLong(String non‑numeric) should throw an exception");
        } catch (Exception e) {
            // Expected path – any exception indicates the conversion failed as intended
            assertTrue("Exception should be a RuntimeException or subclass", e instanceof RuntimeException);
        }
    }
}
