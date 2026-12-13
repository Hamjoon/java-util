package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBUTest {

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

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "muchlongertoken"));

        // Exact match
        assertEquals(1, StringUtilities.count("exact", "exact"));

        // Simple non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("text text", "text"));
        assertEquals(0, StringUtilities.count("no match here", "absent"));

        // Overlapping occurrences
        assertEquals(3, StringUtilities.count("aaaa", "aa")); // positions 0,1,2
        assertEquals(2, StringUtilities.count("ababab", "aba")); // positions 0,2 (overlap allowed)

        // Single‑character token
        assertEquals(3, StringUtilities.count("banana", "a"));
        assertEquals(0, StringUtilities.count("banana", "z"));
    }
}
