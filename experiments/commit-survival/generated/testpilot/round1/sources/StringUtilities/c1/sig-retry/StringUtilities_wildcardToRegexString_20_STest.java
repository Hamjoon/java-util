package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcards – the implementation adds start (^) and end ($) anchors
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$",   StringUtilities.wildcardToRegexString("?"));

        // Mixed wildcards with ordinary characters
        assertEquals("^a.*b.c$", StringUtilities.wildcardToRegexString("a*b?c"));

        // Characters that have special meaning in regular expressions must be escaped
        // Input: .^$()[]{}|\+
        // Expected regex: ^\.\^\$\(\)\[\]\{\}\|\\\+$   (with start/end anchors)
        assertEquals("^\\.\\^\\$\\(\\)\\[\\]\\{\\}\\|\\\\\\+$",
                StringUtilities.wildcardToRegexString(".^$()[]{}|\\+"));

        // Combination of literals, escaped characters and wildcards
        // Input: file_*.txt  ->  ^file_.*\.txt$
        assertEquals("^file_.*\\.txt$", StringUtilities.wildcardToRegexString("file_*.txt"));
    }
}
