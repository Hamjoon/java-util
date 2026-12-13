package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard *
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));

        // Single‑character wildcard ? and literal dot that must be escaped
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));

        // Character class brackets must be escaped, * becomes .*
        assertEquals("^data\\[0-9\\].*\\.csv$", StringUtilities.wildcardToRegexString("data[0-9]*.csv"));

        // Parentheses are special in regex and must be escaped
        assertEquals("^a\\(b\\)c$", StringUtilities.wildcardToRegexString("a(b)c"));

        // Backslash itself must be escaped
        assertEquals("^a\\\\b$", StringUtilities.wildcardToRegexString("a\\b"));

        // Empty pattern should produce a regex that matches only the empty string
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
    }
}
