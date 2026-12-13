package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToInteger(Object)}.
 */
public class Converter_convertToInteger_28_SDTest {

    @Test
    public void testConvertToInteger() {
        // null input → null output
        assertNull("null should be converted to null", Converter.convertToInteger(null));

        // Direct Integer instance
        Integer intVal = 42;
        assertSame("same Integer instance should be returned", intVal,
                Converter.convertToInteger(intVal));

        // Long within Integer range
        Long longVal = 123L;
        assertEquals("Long within range should be converted correctly",
                Integer.valueOf(longVal.intValue()),
                Converter.convertToInteger(longVal));

        // Double that is a whole number
        Double doubleVal = 99.0;
        assertEquals("Double whole number should be converted correctly",
                Integer.valueOf(doubleVal.intValue()),
                Converter.convertToInteger(doubleVal));

        // String containing a valid integer (no surrounding whitespace)
        String strVal = "7";
        assertEquals("String without whitespace should be trimmed and converted",
                Integer.valueOf(7),
                Converter.convertToInteger(strVal));

        // String with surrounding whitespace should cause an exception
        try {
            Converter.convertToInteger("  7  ");
            fail("Expected IllegalArgumentException for whitespace‑surrounded string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // String that cannot be parsed → expect NumberFormatException
        try {
            Converter.convertToInteger("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException e) {
            // expected
        }

        // Value outside Integer range → expect an exception (type may vary)
        try {
            Converter.convertToInteger(Long.MAX_VALUE);
            fail("Expected exception for value outside Integer range");
        } catch (Exception e) {
            // The exact exception type depends on implementation; we only require that an exception is thrown.
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(ArithmeticException.class),
                    Matchers.instanceOf(NumberFormatException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)
            ));
        }
    }
}
