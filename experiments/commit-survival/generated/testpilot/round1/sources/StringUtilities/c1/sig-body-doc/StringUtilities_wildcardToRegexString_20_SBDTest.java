package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard '*'
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));

        // Single character wildcard '?'
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Combination of literals, '*', and '.' (which must be escaped)
        assertEquals("^a.*b\\.c$", StringUtilities.wildcardToRegexString("a*b.c"));

        // Characters that are special in regex must be escaped
        assertEquals("^\\(test\\)\\[\\]$", StringUtilities.wildcardToRegexString("(test)[]"));

        // Backslash itself must be escaped
        assertEquals("^\\\\$", StringUtilities.wildcardToRegexString("\\"));

        // More realistic file pattern
        assertEquals("^file_.*\\.txt$", StringUtilities.wildcardToRegexString("file_*.txt"));

        // Empty input should produce a regex that matches only the empty string
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
    }
}
