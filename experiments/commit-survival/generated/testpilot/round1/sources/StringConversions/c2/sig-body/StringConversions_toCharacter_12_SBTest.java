package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringConversions_toCharacter_12_SBTest {

    @Test
    public void testToCharacter() {
        // Empty string should return the null character (char)0
        assertEquals('\0', StringConversions.toCharacter("", null));

        // Single‑character string should return that character
        assertEquals('Z', StringConversions.toCharacter("Z", null));

        // Numeric string should be parsed as an integer and cast to char (e.g., "65" -> 'A')
        assertEquals('A', StringConversions.toCharacter("65", null));

        // Unicode escape sequence (e.g., "\\u0042" -> 'B')
        assertEquals('B', StringConversions.toCharacter("\\u0042", null));

        // Numeric string that overflows Integer.parseInt should cause IllegalArgumentException
        try {
            StringConversions.toCharacter("9999999999", null);
            fail("Expected IllegalArgumentException for overflow numeric string");
        } catch (IllegalArgumentException e) {
            // expected – verify the cause is a NumberFormatException
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }
}
