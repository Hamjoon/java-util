package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;

/**
 * Tests for {@link Converter#convert2long(Object)}.
 */
public class Converter_convert2long_27_STest {

    // Simple POJO whose toString returns a numeric value.
    private static class NumericToString {
        @Override
        public String toString() {
            return "77";
        }
    }

    @Test
    public void testConvert2long() {
        // null → 0
        assertEquals(0L, Converter.convert2long(null));

        // Primitive wrappers and primitives
        assertEquals(123L, Converter.convert2long(123));          // int
        assertEquals(123L, Converter.convert2long(123L));        // long
        assertEquals(123L, Converter.convert2long(123.0));       // double
        assertEquals(123L, Converter.convert2long(123.0f));      // float

        // Boolean values
        assertEquals(0L, Converter.convert2long(false));
        assertEquals(1L, Converter.convert2long(true));

        // Strings (no surrounding whitespace)
        assertEquals(123L, Converter.convert2long("123"));
        // The original test used a string with surrounding whitespace which
        // Converter.convert2long does not trim.  Expect a NumberFormatException.
        try {
            Converter.convert2long(" 42 ");
            fail("Expected NumberFormatException for string with surrounding whitespace");
        } catch (NumberFormatException expected) {
            // expected
        }

        // BigInteger
        assertEquals(999L, Converter.convert2long(new BigInteger("999")));

        // Object with a numeric toString()
        assertEquals(77L, Converter.convert2long(new NumericToString()));

        // Invalid numeric string should throw NumberFormatException
        try {
            Converter.convert2long("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected exception
        }
    }
}
