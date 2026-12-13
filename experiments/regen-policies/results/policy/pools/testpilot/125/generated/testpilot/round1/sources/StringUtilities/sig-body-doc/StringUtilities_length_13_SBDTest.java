package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SBDTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string should return 0
        assertEquals(0, StringUtilities.length(""));

        // Regular ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // String with whitespace characters
        assertEquals(3, StringUtilities.length(" a "));

        // Unicode surrogate pair (emoji) – length counts UTF‑16 code units, so it is 2
        String emoji = "\uD83D\uDE00"; // 😀
        assertEquals(2, StringUtilities.length(emoji));

        // Longer alphabetic string
        String alphabet = "abcdefghijklmnopqrstuvwxyz";
        assertEquals(26, StringUtilities.length(alphabet));
    }
}
