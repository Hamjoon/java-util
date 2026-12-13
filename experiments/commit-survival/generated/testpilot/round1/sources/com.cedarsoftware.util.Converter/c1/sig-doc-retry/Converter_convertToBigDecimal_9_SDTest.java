package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_9_SDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // empty string should be treated as null (the Converter returns null for empty strings)
        assertNull(Converter.convertToBigDecimal(""));

        // numeric primitive types
        assertEquals(new BigDecimal("123"), Converter.convertToBigDecimal(123));
        assertEquals(new BigDecimal("1234567890123"), Converter.convertToBigDecimal(1234567890123L));
        assertEquals(new BigDecimal("12.34"), Converter.convertToBigDecimal(12.34));

        // numeric strings
        assertEquals(new BigDecimal("56.78"), Converter.convertToBigDecimal("56.78"));
        assertEquals(new BigDecimal("-0.001"), Converter.convertToBigDecimal("-0.001"));

        // already a BigDecimal – should be returned unchanged (same instance)
        BigDecimal original = new BigDecimal("9.99");
        assertSame(original, Converter.convertToBigDecimal(original));

        // non‑numeric string should throw IllegalArgumentException
        try {
            Converter.convertToBigDecimal("not a number");
            fail("Expected IllegalArgumentException for non‑numeric input");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
