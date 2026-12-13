package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBTest {

    @Test
    public void testCount() {
        // null arguments
        assertEquals(0, StringUtilities.count(null, "a"));
        assertEquals(0, StringUtilities.count("abc", null));
        assertEquals(0, StringUtilities.count(null, null));

        // empty arguments
        assertEquals(0, StringUtilities.count("", "a"));
        assertEquals(0, StringUtilities.count("abc", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // token longer than content
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // token not present
        assertEquals(0, StringUtilities.count("hello world", "z"));

        // single occurrence
        assertEquals(1, StringUtilities.count("hello world", "world"));

        // multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("one two one two one", "one"));

        // overlapping occurrences (e.g., "aaa" contains "aa" twice)
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // using a CharSequence other than String
        StringBuilder sb = new StringBuilder("ababab");
        assertEquals(3, StringUtilities.count(sb, "ab"));
    }
}
