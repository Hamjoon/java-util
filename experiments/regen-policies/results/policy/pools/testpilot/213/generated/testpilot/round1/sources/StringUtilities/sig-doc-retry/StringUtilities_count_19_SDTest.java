package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDTest {

    @Test
    public void testCount() {
        // Null arguments should yield 0
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));

        // Empty strings
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token longer than content
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // No occurrence
        assertEquals(0, StringUtilities.count("abc", "d"));

        // Single exact match
        assertEquals(1, StringUtilities.count("abc", "abc"));

        // Multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("ababab", "ab"));
        assertEquals(3, StringUtilities.count("abcabcabc", "abc"));
        // The implementation counts overlapping occurrences, so "aaaa" contains "aa" three times:
        // positions 0‑1, 1‑2, and 2‑3.
        assertEquals(3, StringUtilities.count("aaaa", "aa"));
    }
}
