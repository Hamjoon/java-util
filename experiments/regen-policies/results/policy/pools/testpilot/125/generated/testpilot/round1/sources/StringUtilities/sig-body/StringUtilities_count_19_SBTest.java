package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBTest {

    @Test
    public void testCount() {
        // Null arguments
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));

        // Empty arguments
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token longer than content
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // Simple non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("ababa", "ab"));

        // Overlapping occurrences (the implementation increments index by 1)
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // Token equals content
        assertEquals(1, StringUtilities.count("test", "test"));

        // Multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("abcabcabc", "abc"));

        // Case‑sensitivity check
        assertEquals(0, StringUtilities.count("ABC", "abc"));
    }
}
