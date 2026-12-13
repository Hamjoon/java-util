package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // The method does not use the Converter argument, so we can safely pass null.
        Converter dummy = null;

        // 1. Empty string should return the null character (char)0
        assertEquals((char) 0, StringConversions.toCharacter("", dummy));

        // 2. Single‑character string should return that character
        assertEquals('Z', StringConversions.toCharacter("Z", dummy));

        // 3. Numeric string should be parsed as an integer and cast to char
        assertEquals('A', StringConversions.toCharacter("65", dummy));          // 65 -> 'A'
        // Whitespace is **not** trimmed by the implementation, so we expect an exception
        try {
            StringConversions.toCharacter("  66  ", dummy);
            fail("Expected IllegalArgumentException for numeric string with surrounding whitespace");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Unable to parse"));
        }

        // 4. Unicode escape sequence (e.g., "\u0043") should be parsed to the corresponding char
        // The implementation expects a literal backslash followed by 'u' and four hex digits.
        assertEquals('C', StringConversions.toCharacter("\\u0043", dummy));

        // 5. Invalid numeric string (contains non‑digit characters) should cause an IllegalArgumentException
        try {
            StringConversions.toCharacter("12a", dummy);
            fail("Expected IllegalArgumentException for non‑digit input");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the original input
            assertThat(e.getMessage(), containsString("Unable to parse '12a' as a Character"));
        }

        // 6. Completely non‑numeric, non‑unicode string should also result in an IllegalArgumentException
        // (parseUnicodeEscape will fail for an unknown format)
        try {
            StringConversions.toCharacter("notUnicode", dummy);
            fail("Expected IllegalArgumentException for unknown format");
        } catch (IllegalArgumentException e) {
            // The exact message depends on parseUnicodeEscape implementation; we only assert the type.
            assertThat(e, instanceOf(IllegalArgumentException.class));
        }
    }
}
