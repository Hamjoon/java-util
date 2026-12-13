package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigDecimal_10_SBDTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToBigDecimal(null));

        // empty string should be interpreted as zero
        assertEquals("empty string should be zero",
                BigDecimal.ZERO,
                Converter.convertToBigDecimal(""));

        // numeric string
        assertEquals("numeric string conversion",
                new BigDecimal("12345.67"),
                Converter.convertToBigDecimal("12345.67"));

        // integer string
        assertEquals("integer string conversion",
                new BigDecimal("42"),
                Converter.convertToBigDecimal("42"));

        // Long value
        assertEquals("Long conversion",
                new BigDecimal("9876543210"),
                Converter.convertToBigDecimal(Long.valueOf(9876543210L)));

        // Double value (note: double to BigDecimal via string to avoid binary issues)
        assertEquals("Double conversion",
                new BigDecimal("12.34"),
                Converter.convertToBigDecimal(Double.valueOf(12.34)));

        // Existing BigDecimal should be returned unchanged (value‑wise)
        BigDecimal original = new BigDecimal("3.14159");
        BigDecimal result = Converter.convertToBigDecimal(original);
        assertEquals("BigDecimal input should be unchanged", original, result);
        // Ensure it is the same instance (the converter returns the original when possible)
        assertSame("BigDecimal input should be the same instance", original, result);
    }
}
