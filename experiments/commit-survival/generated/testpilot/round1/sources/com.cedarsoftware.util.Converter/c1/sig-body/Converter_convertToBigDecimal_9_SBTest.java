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
        assertEquals(new BigDecimal("123"), Converter.convertToBigDecimal(123));

        // Long conversion
        assertEquals(new BigDecimal("1234567890123"), Converter.convertToBigDecimal(1234567890123L));

        // Double conversion (uses the exact decimal representation of the double)
        assertEquals(new BigDecimal("12.34"), Converter.convertToBigDecimal(12.34));

        // String conversion
        assertEquals(new BigDecimal("45.67"), Converter.convertToBigDecimal("45.67"));

        // BigDecimal input should be returned unchanged (same instance)
        BigDecimal original = new BigDecimal("99.99");
        assertSame(original, Converter.convertToBigDecimal(original));

        // Invalid numeric string should cause an IllegalArgumentException
        try {
            Converter.convertToBigDecimal("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // Completely non‑convertible object should also cause an IllegalArgumentException
        try {
            Converter.convertToBigDecimal(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
