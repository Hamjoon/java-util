package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToInteger(Object)}.
 */
public class Converter_convertToInteger_27_SBTest {

    @Test
    public void testConvertToInteger() {
        // direct Integer instance – should be returned unchanged
        Integer fromInt = 42;
        assertEquals(Integer.valueOf(42), Converter.convertToInteger(fromInt));

        // numeric String – should be parsed
        assertEquals(Integer.valueOf(123), Converter.convertToInteger("123"));

        // Long value – should be narrowed without loss of information
        Long fromLong = 7L;
        assertEquals(Integer.valueOf(7), Converter.convertToInteger(fromLong));

        // Double that represents an integral value – should be converted
        Double fromDouble = 9.0;
        assertEquals(Integer.valueOf(9), Converter.convertToInteger(fromDouble));

        // null input – should return null
        assertNull(Converter.convertToInteger(null));

        // non‑numeric String – should throw IllegalArgumentException
        try {
            Converter.convertToInteger("not a number");
            fail("Expected IllegalArgumentException for non‑numeric String");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the parsing problem
            assertThat(e.getMessage(), Matchers.containsString("int value"));
        }

        // Boolean – should also throw IllegalArgumentException
        try {
            Converter.convertToInteger(Boolean.TRUE);
            fail("Expected IllegalArgumentException for Boolean input");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the parsing problem
            assertThat(e.getMessage(), Matchers.containsString("int value"));
        }
    }
}
