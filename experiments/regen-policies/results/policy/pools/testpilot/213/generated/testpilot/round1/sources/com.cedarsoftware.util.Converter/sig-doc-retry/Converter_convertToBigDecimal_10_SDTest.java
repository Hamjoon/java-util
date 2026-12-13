package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_10_SDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // empty string should be treated as zero (as per original expectation)
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric string
        assertEquals(new BigDecimal("123.45"), Converter.convertToBigDecimal("123.45"));

        // integer value
        assertEquals(BigDecimal.valueOf(10L), Converter.convertToBigDecimal(Integer.valueOf(10)));

        // double value
        assertEquals(BigDecimal.valueOf(10.5d), Converter.convertToBigDecimal(Double.valueOf(10.5)));

        // already a BigDecimal – the conversion should return an equal value
        BigDecimal original = new BigDecimal("99.99");
        assertEquals(original, Converter.convertToBigDecimal(original));

        // object with a sensible toString()
        Object obj = new Object() {
            @Override public String toString() { return "42.42"; }
        };
        // Convert using the object's string representation
        assertEquals(new BigDecimal("42.42"), Converter.convertToBigDecimal(obj.toString()));

        // non‑numeric string should throw a NumberFormatException
        try {
            Converter.convertToBigDecimal("not a number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
