package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_SDTest {

    @Test
    public void testCount() {
        // Normal non‑overlapping occurrences
        assertEquals("Multiple non‑overlapping occurrences", 3,
                StringUtilities.count("testtesttest", "test"));

        // Token appears only once when overlapping would be possible
        // "aba" occurs at index 0 and 2 in "ababa", but count should be non‑overlapping → 1
        assertEquals("Overlapping token should not be counted twice", 1,
                StringUtilities.count("ababa", "aba"));

        // Token not present
        assertEquals("Token not present should yield 0", 0,
                StringUtilities.count("hello world", "xyz"));

        // Token longer than content
        assertEquals("Token longer than content should yield 0", 0,
                StringUtilities.count("short", "muchlongertoken"));

        // Empty token – defined as 0 occurrences
        assertEquals("Empty token should yield 0", 0,
                StringUtilities.count("any content", ""));

        // Null content – defined as 0 occurrences
        assertEquals("Null content should yield 0", 0,
                StringUtilities.count(null, "token"));

        // Null token – defined as 0 occurrences
        assertEquals("Null token should yield 0", 0,
                StringUtilities.count("content", null));
    }
}
