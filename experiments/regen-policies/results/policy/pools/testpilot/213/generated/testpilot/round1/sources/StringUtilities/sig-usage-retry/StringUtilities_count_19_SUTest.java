package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SUTest {

    @Test
    public void testCount() {
        // Simple character counting
        assertEquals(3, StringUtilities.count("hello world", "l"));

        // Multiple non‑overlapping token occurrences
        assertEquals(2, StringUtilities.count("ababab", "ab"));

        // Overlapping tokens are counted (implementation counts overlapping occurrences)
        // "aaaa" contains "aa" at positions 0‑1, 1‑2 and 2‑3 → 3 occurrences
        assertEquals(3, StringUtilities.count("aaaa", "aa"));

        // Token longer than content yields zero matches
        assertEquals(0, StringUtilities.count("short", "longer"));

        // Empty token – defined as zero matches by the implementation
        assertEquals(0, StringUtilities.count("any", ""));

        // Null content should raise NullPointerException
        try {
            StringUtilities.count(null, "a");
            fail("Expected NullPointerException for null content");
        } catch (NullPointerException ignored) {
        }

        // Null token should raise NullPointerException
        try {
            StringUtilities.count("a", null);
            fail("Expected NullPointerException for null token");
        } catch (NullPointerException ignored) {
        }
    }
}
