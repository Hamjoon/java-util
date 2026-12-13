package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDTest {

    @Test
    public void testCount() {
        // Null content should return 0
        assertEquals(0, StringUtilities.count(null, "any"));

        // Null token should return 0
        assertEquals(0, StringUtilities.count("some content", null));

        // Both null should return 0
        assertEquals(0, StringUtilities.count(null, null));

        // Empty token should return 0 (no meaningful token to search for)
        assertEquals(0, StringUtilities.count("anything", ""));

        // Token not present
        assertEquals(0, StringUtilities.count("abcdef", "xyz"));

        // Simple non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("hello hello", "hello"));
        assertEquals(2, StringUtilities.count("abababa", "aba")); // non‑overlapping: "aba" at 0 and 4

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "muchlonger"));

        // Content and token are the same
        assertEquals(1, StringUtilities.count("same", "same"));
    }
}
