package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_11_SDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigDecimal(null));

        // empty string should be treated as zero
        assertEquals("empty string must be zero", BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric primitive types
        assertEquals("int conversion failed", new BigDecimal("123"), Converter.convertToBigDecimal(123));
        assertEquals("long conversion failed", new BigDecimal("1234567890123"), Converter.convertToBigDecimal(1234567890123L));
        assertEquals("double conversion failed", new BigDecimal("12.34"), Converter.convertToBigDecimal(12.34));

        // numeric strings
        assertEquals("numeric string conversion failed", new BigDecimal("56.78"), Converter.convertToBigDecimal("56.78"));

        // already a BigDecimal – should return an equal value
        BigDecimal original = new BigDecimal("9.99");
        assertEquals("BigDecimal input conversion failed", original, Converter.convertToBigDecimal(original));

        // invalid string should throw IllegalArgumentException (as implemented by Converter)
        try {
            Converter.convertToBigDecimal("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
