package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBUTest {

    @Test
    public void testCount() {
        // null arguments
        assertEquals(0, StringUtilities.count((CharSequence) null, "any"));
        assertEquals(0, StringUtilities.count("any", (CharSequence) null));
        assertEquals(0, StringUtilities.count((CharSequence) null, (CharSequence) null));

        // empty arguments
        assertEquals(0, StringUtilities.count("", "token"));
        assertEquals(0, StringUtilities.count("content", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // token longer than content
        assertEquals(0, StringUtilities.count("short", "muchlongertoken"));

        // simple non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("cat dog cat", "cat"));
        assertEquals(3, StringUtilities.count("aaa bbb aaa bbb aaa", "aaa"));

        // overlapping occurrences – the implementation increments the start index by 1,
        // therefore overlapping matches are counted.
        assertEquals(2, StringUtilities.count("aaa", "aa")); // matches at 0 and 1
        assertEquals(3, StringUtilities.count("ababab", "aba")); // matches at 0, 2 and (no further)

        // case where token appears only once
        assertEquals(1, StringUtilities.count("single", "sing"));
        // token not present
        assertEquals(0, StringUtilities.count("nothing here", "absent"));
    }
}
