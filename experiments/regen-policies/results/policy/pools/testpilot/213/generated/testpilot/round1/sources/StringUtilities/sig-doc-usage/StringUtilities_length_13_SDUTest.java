package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SDUTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string has length 0
        assertEquals(0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // String containing spaces
        assertEquals(11, StringUtilities.length("Hello World"));

        // Unicode surrogate pair (emoji) counts as two char units
        String emoji = "\uD83D\uDE00"; // 😀
        assertEquals(2, StringUtilities.length(emoji));

        // Mixed string with regular chars and a surrogate pair
        String mixed = "A\uD83D\uDE00B";
        // 'A' (1) + emoji (2) + 'B' (1) = 4 char units
        assertEquals(4, StringUtilities.length(mixed));
    }
}
