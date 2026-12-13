package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SBDUTest {

    @Test
    public void testCount() {
        // Null arguments
        assertEquals(0, StringUtilities.count((CharSequence) null, "token"));
        assertEquals(0, StringUtilities.count("content", (CharSequence) null));
        assertEquals(0, StringUtilities.count((CharSequence) null, (CharSequence) null));

        // Empty strings
        assertEquals(0, StringUtilities.count("", "any"));
        assertEquals(0, StringUtilities.count("any", ""));
        assertEquals(0, StringUtilities.count("", ""));

        // Token not present
        assertEquals(0, StringUtilities.count("hello world", "xyz"));

        // Token equal to content
        assertEquals(1, StringUtilities.count("exact", "exact"));

        // Non‑overlapping occurrences
        assertEquals(2, StringUtilities.count("cat dog cat dog", "cat"));
        assertEquals(3, StringUtilities.count("ababab", "ab"));

        // Overlapping occurrences – the implementation increments the start index by 1,
        // therefore overlapping matches are counted.
        assertEquals(2, StringUtilities.count("aaa", "aa")); // matches at 0 and 1
        assertEquals(3, StringUtilities.count("aaaa", "aa")); // matches at 0,1,2

        // Using a CharSequence other than String (e.g., StringBuilder)
        CharSequence content = new StringBuilder("banana");
        CharSequence token = new StringBuilder("ana");
        assertEquals(2, StringUtilities.count(content, token)); // "banana" contains "ana" twice (overlapping)

        // Token longer than content
        assertEquals(0, StringUtilities.count("short", "much longer token"));
    }
}
