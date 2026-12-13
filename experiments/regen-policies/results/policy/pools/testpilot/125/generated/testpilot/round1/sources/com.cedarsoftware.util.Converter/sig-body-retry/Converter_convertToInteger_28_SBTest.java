package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToInteger(Object)}.
 */
public class Converter_convertToInteger_28_SBTest {

    @Test
    public void testConvertToInteger() {
        // Direct Integer should be returned unchanged
        Integer original = 42;
        assertEquals(original, Converter.convertToInteger(original));

        // Numeric String should be parsed
        assertEquals(Integer.valueOf(123), Converter.convertToInteger("123"));

        // String with surrounding whitespace is NOT accepted by the current implementation
        try {
            Converter.convertToInteger(" 456 ");
            fail("Expected an exception for whitespace‑surrounded numeric string");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
        }

        // Floating‑point numbers should be converted by truncation (floor toward zero)
        assertEquals(Integer.valueOf(12), Converter.convertToInteger(12.9));
        assertEquals(Integer.valueOf(-7), Converter.convertToInteger(-7.3));

        // Null input should yield null rather than throwing
        assertNull(Converter.convertToInteger(null));

        // Non‑numeric String should cause a conversion exception – we accept any RuntimeException
        try {
            Converter.convertToInteger("not-a-number");
            fail("Expected an exception when converting a non‑numeric string to Integer");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
