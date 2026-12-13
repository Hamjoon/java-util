package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toCharacter(Object, Converter)}.
 */
public class StringConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Empty string should return the null character (char)0
        assertEquals((char) 0, StringConversions.toCharacter("", mockConverter));

        // 2. Single‑character string should return that character
        assertEquals('x', StringConversions.toCharacter("x", mockConverter));

        // 3. Numeric string should be interpreted as a Unicode code point
        assertEquals('A', StringConversions.toCharacter("65", mockConverter));          // 65 → 'A'

        // 4. Whitespace‑padded numeric strings are **not** trimmed by the implementation,
        //    so they should cause an IllegalArgumentException.
        try {
            StringConversions.toCharacter("  65  ", mockConverter);
            fail("Expected IllegalArgumentException for whitespace‑padded numeric input");
        } catch (IllegalArgumentException e) {
            // expected – message should contain the original (un‑trimmed) value
            assertTrue(e.getMessage().contains("  65  "));
        }

        // 5. Unicode escape sequence (e.g. "\u0041") should be parsed correctly
        assertEquals('A', StringConversions.toCharacter("\\u0041", mockConverter));

        // 6. Invalid numeric string should cause IllegalArgumentException
        try {
            StringConversions.toCharacter("not-a-number", mockConverter);
            fail("Expected IllegalArgumentException for non‑numeric, non‑unicode input");
        } catch (IllegalArgumentException e) {
            // expected – message should contain the original value
            assertTrue(e.getMessage().contains("not-a-number"));
        }

        // 7. Passing a non‑String object should result in a ClassCastException
        try {
            StringConversions.toCharacter(123, mockConverter);
            fail("Expected ClassCastException when input is not a String");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
