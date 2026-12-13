package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_length_13_STest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals("Length of null should be 0", 0, StringUtilities.length(null));

        // Empty string
        assertEquals("Length of empty string should be 0", 0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals("Length of \"abc\" should be 3", 3, StringUtilities.length("abc"));

        // String with whitespace
        assertEquals("Length of \" a b \" should be 5", 5, StringUtilities.length(" a b "));

        // Unicode surrogate pair (emoji) counts as two UTF‑16 code units
        String emoji = "\uD83D\uDE00"; // 😀
        assertEquals("Length of emoji surrogate pair should be 2", 2, StringUtilities.length(emoji));

        // String containing mixed characters
        String mixed = "a\uD83D\uDE00b";
        // a (1) + surrogate pair (2) + b (1) = 4
        assertEquals("Length of mixed string should be 4", 4, StringUtilities.length(mixed));
    }
}
