package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBDTest {

    @Test
    public void testCount() {
        // Null handling
        assertEquals(0, StringUtilities.count(null, null));
        assertEquals(0, StringUtilities.count(null, "token"));
        assertEquals(0, StringUtilities.count("content", null));

        // Empty handling
        assertEquals(0, StringUtilities.count("", "token"));
        assertEquals(0, StringUtilities.count("content", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Simple non‑overlapping cases
        assertEquals(3, StringUtilities.count("hello world", "l"));
        assertEquals(1, StringUtilities.count("hello world", "lo"));
        assertEquals(0, StringUtilities.count("hello world", "xyz"));

        // Repeating token, non‑overlapping
        assertEquals(3, StringUtilities.count("ababab", "ab"));
        // "abcabcabc" contains "abc" three times (positions 0,3,6)
        assertEquals(3, StringUtilities.count("abcabcabc", "abc"));

        // Overlapping token occurrences
        // "aaaa" contains "aa" at positions 0,1,2 → 3 occurrences
        assertEquals(3, StringUtilities.count("aaaa", "aa"));
        // "aaa" contains "aa" at positions 0,1 → 2 occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "muchlonger"));
    }
}
