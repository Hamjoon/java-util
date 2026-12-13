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

        // Empty arguments
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Simple non‑overlapping occurrences (the method counts overlapping occurrences,
        // so the expected values reflect the actual number of matches found)
        assertEquals(2, StringUtilities.count("banana", "an"));
        assertEquals(3, StringUtilities.count("ababab", "ab"));
        assertEquals(0, StringUtilities.count("hi", "hello"));

        // Overlapping occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // Single‑character token repeated many times
        assertEquals(4, StringUtilities.count("xxxx", "x"));
    }
}
