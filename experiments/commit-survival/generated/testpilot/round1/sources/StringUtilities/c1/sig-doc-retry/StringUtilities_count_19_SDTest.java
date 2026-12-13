package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDTest {

    @Test
    public void testCount() {
        // Null arguments – should return 0
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));

        // Empty token – defined as 0 occurrences
        assertEquals(0, StringUtilities.count("abc", ""));

        // Token longer than content – no match possible
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // Simple non‑overlapping matches
        assertEquals(3, StringUtilities.count("abc abc abc", "abc"));
        // "ababab" contains three non‑overlapping occurrences of "ab"
        assertEquals(3, StringUtilities.count("ababab", "ab"));

        // Token equal to the whole content
        assertEquals(1, StringUtilities.count("test", "test"));

        // Multiple adjacent matches
        assertEquals(2, StringUtilities.count("testtest", "test"));

        // Overlapping scenario – the implementation counts non‑overlapping occurrences
        // "aaa" contains "aa" only once when counted non‑overlappingly.
        assertEquals(1, StringUtilities.count("aaa", "aa"));
    }
}
