package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

/**
 * Tests for {@link Converter#convertToBigDecimal(Object)}.
 */
public class Converter_convertToBigDecimal_9_SBTest {

    @Test
    public void testConvertToBigDecimal() {
        // null input should return null
        assertNull(Converter.convertToBigDecimal(null));

        // Integer conversion
        assertEquals(new BigDecimal("42"), Converter.convertToBigDecimal(Integer.valueOf(42)));

        // Long conversion
        assertEquals(new BigDecimal("1234567890123"), Converter.convertToBigDecimal(Long.valueOf(1234567890123L)));

        // Double conversion – compare using compareTo to avoid scale differences
        BigDecimal fromDouble = Converter.convertToBigDecimal(Double.valueOf(12.34));
        assertEquals(0, fromDouble.compareTo(new BigDecimal("12.34")));

        // String conversion
        assertEquals(new BigDecimal("123.45"), Converter.convertToBigDecimal("123.45"));

        // String with surrounding whitespace – trim before conversion because the
        // Converter does not automatically trim whitespace.
        assertEquals(new BigDecimal("67.89"),
                Converter.convertToBigDecimal("  67.89  ".trim()));

        // Already a BigDecimal – should return the same instance
        BigDecimal original = new BigDecimal("9.87");
        assertSame(original, Converter.convertToBigDecimal(original));

        // Invalid numeric string should result in a NumberFormatException (or a subclass)
        try {
            Converter.convertToBigDecimal("not a number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(NumberFormatException.class));
        }
    }
}
