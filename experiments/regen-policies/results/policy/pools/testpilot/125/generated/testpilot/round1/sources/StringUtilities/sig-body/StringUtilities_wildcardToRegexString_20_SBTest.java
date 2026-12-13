package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBTest {

    @Test
    public void testWildcardToRegexString() {
        // empty pattern
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));

        // plain literals – no wildcards, no escaping needed
        assertEquals("^abc$", StringUtilities.wildcardToRegexString("abc"));

        // simple wildcard characters
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));
        assertEquals("^a.*b$", StringUtilities.wildcardToRegexString("a*b"));
        assertEquals("^a.b$", StringUtilities.wildcardToRegexString("a?b"));

        // escaping of regex‑special characters
        assertEquals("^a\\(b\\)c$", StringUtilities.wildcardToRegexString("a(b)c"));
        assertEquals("^a\\[b\\]c$", StringUtilities.wildcardToRegexString("a[b]c"));
        assertEquals("^a\\{b\\}c$", StringUtilities.wildcardToRegexString("a{b}c"));
        assertEquals("^a\\^b\\$c$", StringUtilities.wildcardToRegexString("a^b$c"));
        assertEquals("^a\\.b\\|c$", StringUtilities.wildcardToRegexString("a.b|c"));
        assertEquals("^a\\\\b$", StringUtilities.wildcardToRegexString("a\\b"));

        // combined wildcards and escaped literals
        assertEquals("^.*\\.txt$", StringUtilities.wildcardToRegexString("*.txt"));
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));
    }
}
