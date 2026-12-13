package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDUTest {

    @Test
    public void testCount() {
        // null arguments
        assertEquals(0, StringUtilities.count((CharSequence) null, "a"));
        assertEquals(0, StringUtilities.count("abc", (CharSequence) null));

        // empty token – defined to return 0
        assertEquals(0, StringUtilities.count("abc", ""));

        // token longer than content
        assertEquals(0, StringUtilities.count("ab", "abc"));

        // exact match
        assertEquals(1, StringUtilities.count("abc", "abc"));

        // multiple non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("ababab", "ab"));

        // overlapping occurrences – current implementation counts overlapping occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // token appears at start and end
        assertEquals(2, StringUtilities.count("testtest", "test"));

        // empty content
        assertEquals(0, StringUtilities.count("", "a"));

        // both empty – defined to return 0
        assertEquals(0, StringUtilities.count("", ""));
    }
}
