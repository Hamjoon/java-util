package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBDTest {

    @Test
    public void testCount() {
        // Null arguments
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));

        // Empty strings
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token not present
        assertEquals(0, StringUtilities.count("abc", "d"));

        // Simple non‑overlapping matches
        assertEquals(1, StringUtilities.count("abc", "a"));
        assertEquals(1, StringUtilities.count("hello world", "world"));
        assertEquals(2, StringUtilities.count("ababa", "ab"));
        assertEquals(1, StringUtilities.count("same", "same"));

        // Overlapping matches
        assertEquals(2, StringUtilities.count("aaa", "aa"));   // "aa" at 0‑1 and 1‑2
        assertEquals(3, StringUtilities.count("aaaa", "aa")); // positions 0‑1, 1‑2, 2‑3
        assertEquals(2, StringUtilities.count("ababa", "aba")); // overlapping at 0‑2 and 2‑4

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "longerToken"));
    }
}
