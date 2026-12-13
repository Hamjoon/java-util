package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDUTest {

    @Test
    public void testCount() {
        // Normal non‑overlapping occurrences
        assertEquals("Count of \"text\" in \"text text\" should be 2",
                2, StringUtilities.count("text text", "text"));

        // Overlapping tokens – should count non‑overlapping only
        // "aba" appears at positions 0 and 4 in "abababa"
        assertEquals("Non‑overlapping count of \"aba\" in \"abababa\" should be 2",
                2, StringUtilities.count("abababa", "aba"));

        // Token longer than content
        assertEquals("Token longer than content should yield 0",
                0, StringUtilities.count("short", "muchlongertoken"));

        // Empty token – defined to return 0 (avoids infinite loop)
        assertEquals("Empty token should yield 0",
                0, StringUtilities.count("any content", ""));

        // Null content or token – defined to return 0
        assertEquals("Null content should yield 0",
                0, StringUtilities.count(null, "token"));
        assertEquals("Null token should yield 0",
                0, StringUtilities.count("content", null));
        assertEquals("Both null should yield 0",
                0, StringUtilities.count(null, null));

        // Case‑sensitivity check
        assertEquals("Method is case‑sensitive; \"t\" does not match \"T\"",
                0, StringUtilities.count("Text", "t"));
        assertEquals("Case‑sensitive match works",
                1, StringUtilities.count("Text", "T"));
    }
}
