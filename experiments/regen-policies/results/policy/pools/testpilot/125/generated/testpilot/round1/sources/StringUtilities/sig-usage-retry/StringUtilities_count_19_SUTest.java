package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SUTest {

    @Test
    public void testCount() {
        // Overlapping occurrences are counted
        assertEquals(3, StringUtilities.count("abababa", "aba"));

        // Token not present
        assertEquals(0, StringUtilities.count("hello world", "x"));

        // Multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("testtesttest", "test"));

        // Case‑sensitivity (method is case‑sensitive)
        assertEquals(0, StringUtilities.count("Text", "t"));

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "longerToken"));

        // Empty token should be treated as no match
        assertEquals(0, StringUtilities.count("any content", ""));

        // Null arguments should be handled gracefully
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));
    }
}
