package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToInteger(Object)}.
 */
public class Converter_convertToInteger_26_SDTest {

    @Test
    public void testConvertToInteger() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToInteger(null));

        // Integer input should be returned unchanged (same instance)
        Integer original = 42;
        Integer result = Converter.convertToInteger(original);
        assertSame("Integer instance should be returned unchanged", original, result);

        // String that represents a number should be parsed
        assertEquals("String numeric conversion failed", Integer.valueOf(123),
                Converter.convertToInteger("123"));

        // String with surrounding whitespace is NOT trimmed by the current implementation,
        // therefore it should throw an IllegalArgumentException.
        try {
            Converter.convertToInteger("  -5  ");
            fail("Expected IllegalArgumentException for string with surrounding whitespace");
        } catch (Exception e) {
            assertThat("Exception type mismatch",
                    e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // Double should be converted by truncating the fractional part
        assertEquals("Double conversion failed", Integer.valueOf(7),
                Converter.convertToInteger(7.9));

        // Boolean true/false should map to 1/0
        assertEquals("Boolean TRUE conversion failed", Integer.valueOf(1),
                Converter.convertToInteger(Boolean.TRUE));
        assertEquals("Boolean FALSE conversion failed", Integer.valueOf(0),
                Converter.convertToInteger(Boolean.FALSE));

        // An invalid numeric string should cause an IllegalArgumentException
        try {
            Converter.convertToInteger("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (Exception e) {
            assertThat("Exception type mismatch",
                    e, Matchers.instanceOf(IllegalArgumentException.class));
        }
    }
}
