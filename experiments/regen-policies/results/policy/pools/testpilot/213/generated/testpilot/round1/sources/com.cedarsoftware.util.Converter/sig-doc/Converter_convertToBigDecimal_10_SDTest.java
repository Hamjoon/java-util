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

        // empty string should be treated as zero
        assertEquals(BigDecimal.ZERO, Converter.convertToBigDecimal(""));

        // numeric string
        assertEquals(new BigDecimal("123.45"), Converter.convertToBigDecimal("123.45"));

        // integer value
        assertEquals(BigDecimal.valueOf(10L), Converter.convertToBigDecimal(Integer.valueOf(10)));

        // double value
        assertEquals(BigDecimal.valueOf(10.5d), Converter.convertToBigDecimal(Double.valueOf(10.5)));

        // already a BigDecimal
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convertToBigDecimal(original));

        // object with a sensible toString()
        Object obj = new Object() {
            @Override public String toString() { return "42.42"; }
        };
        assertEquals(new BigDecimal("42.42"), Converter.convertToBigDecimal(obj));

        // non‑numeric string should throw a NumberFormatException
        try {
            Converter.convertToBigDecimal("not a number");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException ignored) {
            // expected
        }
    }
}
