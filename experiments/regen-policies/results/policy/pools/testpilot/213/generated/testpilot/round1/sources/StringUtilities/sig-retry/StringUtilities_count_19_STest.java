package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_STest {

    @Test
    public void testCount() {
        // Normal non‑overlapping occurrences
        assertEquals(3, StringUtilities.count("one two three two one two", "two"));
        // Overlapping tokens – the current implementation counts overlapping occurrences
        assertEquals(2, StringUtilities.count("aaa", "aa")); // "aa" at 0 and 1
        // Token at the very start and end
        assertEquals(2, StringUtilities.count("ababa", "ab"));
        // Content shorter than token
        assertEquals(0, StringUtilities.count("hi", "hello"));
        // Empty content
        assertEquals(0, StringUtilities.count("", "any"));
        // Empty token – defined as 0 occurrences
        assertEquals(0, StringUtilities.count("some text", ""));
        // Both content and token empty
        assertEquals(0, StringUtilities.count("", ""));
        // Null content or token – should be treated as 0 occurrences
        assertEquals(0, StringUtilities.count(null, "token"));
        assertEquals(0, StringUtilities.count("content", null));
        assertEquals(0, StringUtilities.count(null, null));
    }
}
