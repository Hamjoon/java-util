package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBDTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals("Null string should have length 0", 0, StringUtilities.length(null));

        // Empty string
        assertEquals("Empty string should have length 0", 0, StringUtilities.length(""));

        // Regular ASCII string
        assertEquals("Simple ASCII string length mismatch", 5, StringUtilities.length("Hello"));

        // String with whitespace and punctuation
        assertEquals("String with spaces and punctuation length mismatch", 13,
                StringUtilities.length("Hello, World!"));

        // String containing a surrogate pair (e.g., an emoji). The length counts UTF‑16 code units,
        // so the surrogate pair contributes 2 to the length.
        String emoji = "\uD83D\uDE00"; // 😀
        assertEquals("Emoji surrogate pair should count as length 2", 2, StringUtilities.length(emoji));

        // Mixed string with surrogate pair and regular characters
        String mixed = "A" + emoji + "B";
        assertEquals("Mixed string length mismatch", 4, StringUtilities.length(mixed));

        // Long string (repeating pattern) to ensure no overflow or off‑by‑one errors
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("ab");
        }
        String longString = sb.toString();
        assertEquals("Long string length mismatch", 2000, StringUtilities.length(longString));
    }
}
