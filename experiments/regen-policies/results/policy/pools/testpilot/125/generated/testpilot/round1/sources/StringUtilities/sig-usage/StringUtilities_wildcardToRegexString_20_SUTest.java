package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SUTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard *
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));

        // Simple wildcard ?
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Combination with extension
        assertEquals("^.*\\.txt$", StringUtilities.wildcardToRegexString("*.txt"));

        // Single‑character wildcard before extension
        assertEquals("^.\\.txt$", StringUtilities.wildcardToRegexString("?.txt"));

        // Mixed * and ? inside a filename
        assertEquals("^file.\\..*$", StringUtilities.wildcardToRegexString("file?.*"));

        // More complex pattern
        assertEquals("^a.*b.c$", StringUtilities.wildcardToRegexString("a*b?c"));

        // No wildcards – should be escaped and anchored
        assertEquals("^noWildcard$", StringUtilities.wildcardToRegexString("noWildcard"));

        // Empty string – should produce an empty‑match regex
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
    }
}
