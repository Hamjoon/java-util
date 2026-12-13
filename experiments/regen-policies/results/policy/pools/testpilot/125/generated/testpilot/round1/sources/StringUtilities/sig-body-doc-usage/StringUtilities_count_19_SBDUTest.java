package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBDUTest {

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

        // Simple non‑overlapping counts
        assertEquals(2, StringUtilities.count("text", "t"));
        assertEquals(2, StringUtilities.count("text text", "text"));

        // Token longer than content
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // Case‑sensitivity (method is case‑sensitive)
        assertEquals(0, StringUtilities.count("Text", "text"));

        // Overlapping occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa"));          // "aa" at 0 and 1
        assertEquals(2, StringUtilities.count("ababa", "ab"));       // "ab" at 0 and 2
        assertEquals(2, StringUtilities.count("ababa", "aba"));      // "aba" at 0 and 2

        // Multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("catcatcat", "cat"));
    }
}
