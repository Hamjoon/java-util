package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SDUTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard with extension
        assertEquals("^.*\\.txt$", StringUtilities.wildcardToRegexString("*.txt"));

        // Single character wildcard
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Only asterisk wildcard
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));

        // Mixed wildcards and literal characters that need escaping
        // Input: "?a?.*b"
        //   "?": .          (any single character)
        //   "a": a
        //   "?": .          (any single character)
        //   ".": \.         (escaped literal dot)
        //   "*": .*         (zero or more of any character)
        //   "b": b
        // Expected regex: ^.a.\..*b$
        assertEquals("^.a.\\..*b$", StringUtilities.wildcardToRegexString("?a?.*b"));

        // No wildcards – just escape regex meta‑characters
        assertEquals("^file\\.txt$", StringUtilities.wildcardToRegexString("file.txt"));

        // Empty string – should match only the empty string
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));

        // String containing several regex meta‑characters
        // Input: "a+b?.txt" -> a\+b . \.txt
        assertEquals("^a\\+b.\\.txt$", StringUtilities.wildcardToRegexString("a+b?.txt"));

        // Complex pattern with brackets and parentheses
        // Input: "data[0]?(*).log"
        // Expected: ^data\\[0\\].\\(.*\\)\\.log$
        assertEquals("^data\\[0\\].\\(.*\\)\\.log$", StringUtilities.wildcardToRegexString("data[0]?(*).log"));
    }
}
