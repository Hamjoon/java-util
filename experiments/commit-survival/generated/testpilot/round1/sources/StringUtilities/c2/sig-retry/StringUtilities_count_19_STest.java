package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_count_19_STest {

    @Test
    public void testCount() {
        // Normal case – multiple non‑overlapping occurrences
        assertEquals("Count of 'l' in 'hello world' should be 3", 3,
                StringUtilities.count("hello world", "l"));

        // Token longer than content – should be 0
        assertEquals("Token longer than content must yield 0", 0,
                StringUtilities.count("short", "muchlonger"));

        // Empty token – defined as 0 occurrences
        assertEquals("Empty token must yield 0", 0,
                StringUtilities.count("any content", ""));

        // Null token – defined as 0 occurrences
        assertEquals("Null token must yield 0", 0,
                StringUtilities.count("any content", null));

        // Null content – defined as 0 occurrences
        assertEquals("Null content must yield 0", 0,
                StringUtilities.count(null, "token"));

        // Empty content – should be 0 regardless of token
        assertEquals("Empty content must yield 0", 0,
                StringUtilities.count("", "token"));

        // Token appears only once
        assertEquals("Single occurrence should be counted", 1,
                StringUtilities.count("once", "once"));

        // Token appears multiple times, non‑overlapping
        // In the string "ababab", the token "ab" occurs 3 times non‑overlapping
        assertEquals("Non‑overlapping multiple occurrences", 3,
                StringUtilities.count("ababab", "ab"));

        // Overlapping tokens – count should be overlapping (as per current implementation)
        // In "aaaa", the token "aa" occurs 3 times when overlapping is allowed
        assertEquals("Overlapping tokens counted overlapping", 3,
                StringUtilities.count("aaaa", "aa"));
    }
}
