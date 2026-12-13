package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBTest {

    @Test
    public void testCount() {
        // Null arguments
        assertEquals(0, StringUtilities.count(null, "token"));
        assertEquals(0, StringUtilities.count("content", null));
        assertEquals(0, StringUtilities.count(null, null));

        // Empty arguments
        assertEquals(0, StringUtilities.count("", "token"));
        assertEquals(0, StringUtilities.count("content", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token longer than content
        assertEquals(0, StringUtilities.count("hi", "hello"));

        // Simple non‑overlapping count
        assertEquals(3, StringUtilities.count("hello world", "l"));
        assertEquals(2, StringUtilities.count("banana", "an"));
        assertEquals(1, StringUtilities.count("test", "test"));

        // Overlapping occurrences
        assertEquals(3, StringUtilities.count("aaaa", "aa")); // "aa" at 0,1,2
        // Updated expectation to match overlapping count behavior of StringUtilities.count
        assertEquals(3, StringUtilities.count("abababa", "aba")); // "aba" at 0,2,4
    }
}
