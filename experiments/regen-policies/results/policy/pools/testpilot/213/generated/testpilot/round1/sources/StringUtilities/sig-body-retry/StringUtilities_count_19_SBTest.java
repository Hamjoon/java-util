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

        // token not present
        assertEquals(0, StringUtilities.count("hello", "z"));

        // multiple non‑overlapping occurrences
        // "ab" appears three times in "ababab": positions 0, 2 and 4
        assertEquals(3, StringUtilities.count("ababab", "ab"));

        // overlapping occurrences (implementation increments index by 1)
        assertEquals(2, StringUtilities.count("aaa", "aa"));

        // token equals content
        assertEquals(1, StringUtilities.count("test", "test"));

        // token longer than content
        assertEquals(0, StringUtilities.count("hi", "hello"));

        // Unicode handling
        assertEquals(1, StringUtilities.count("café", "é"));

        // using other CharSequence implementations
        assertEquals(1, StringUtilities.count(new StringBuilder("hello world"),
                                              new StringBuilder("world")));
    }
}
