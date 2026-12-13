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

        // Empty content or token
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token not present
        assertEquals(0, StringUtilities.count("abc", "d"));
        assertEquals(0, StringUtilities.count("abc", "abcd"));

        // Simple non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("abcabc", "abc"));
        assertEquals(1, StringUtilities.count("abc", "abc"));

        // Overlapping occurrences
        assertEquals(3, StringUtilities.count("aaaa", "aa"));          // "aa" at 0,1,2
        assertEquals(3, StringUtilities.count("abababa", "aba"));    // "aba" at 0,2,4

        // Using a different CharSequence implementation
        StringBuilder sb = new StringBuilder("xyzxyzxyz");
        assertEquals(3, StringUtilities.count(sb, "xyz"));
    }
}
