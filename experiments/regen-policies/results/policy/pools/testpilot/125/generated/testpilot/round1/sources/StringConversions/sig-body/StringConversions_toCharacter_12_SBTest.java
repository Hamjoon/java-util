package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // 1. Empty string should return the null character (char)0
        assertEquals((char)0, StringConversions.toCharacter("", null));

        // 2. Single‑character string should return that character
        assertEquals('Z', StringConversions.toCharacter("Z", null));
        assertEquals(' ', StringConversions.toCharacter(" ", null));

        // 3. All‑digit string should be parsed as an integer code point
        assertEquals('A', StringConversions.toCharacter("65", null));   // 65 -> 'A'
        assertEquals('\n', StringConversions.toCharacter("10", null)); // 10 -> newline

        // 4. Unicode escape sequence should be interpreted correctly
        // "\u0042" is the character 'B'
        assertEquals('B', StringConversions.toCharacter("\\u0042", null));

        // 5. Non‑digit, non‑unicode string falls back to parseUnicodeEscape.
        // The implementation of parseUnicodeEscape returns the first character
        // when the string is not a valid escape. Verify this behaviour.
        assertEquals('x', StringConversions.toCharacter("xyz", null));

        // 6. Invalid numeric string (e.g., too large for Integer) should throw
        // IllegalArgumentException wrapping the original NumberFormatException.
        try {
            StringConversions.toCharacter("9999999999", null);
            fail("Expected IllegalArgumentException for out‑of‑range numeric string");
        } catch (IllegalArgumentException e) {
            // Expected path – verify the cause is a NumberFormatException
            assertTrue(e.getCause() instanceof NumberFormatException);
        }

        // 7. Null input should result in a NullPointerException (the method casts to String)
        try {
            StringConversions.toCharacter(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException e) {
            // Expected – nothing to assert further
        }
    }
}
