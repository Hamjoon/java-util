package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_length_13_SDTest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals(0, StringUtilities.length(null));

        // Empty string
        assertEquals(0, StringUtilities.length(""));

        // Simple ASCII string
        assertEquals(5, StringUtilities.length("Hello"));

        // String with spaces
        assertEquals(11, StringUtilities.length("Hello World"));

        // Emoji (surrogate pair) – length() counts code units, not code points
        String emoji = "😀"; // U+1F600, represented by two UTF‑16 code units
        assertEquals(2, StringUtilities.length(emoji));

        // Combining character sequence – also two code units
        String combining = "e\u0301"; // 'e' + COMBINING ACUTE ACCENT
        assertEquals(2, StringUtilities.length(combining));
    }
}
