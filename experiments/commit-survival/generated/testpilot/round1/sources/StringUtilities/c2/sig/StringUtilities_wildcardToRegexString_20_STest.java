package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcards
        assertEquals(".*", StringUtilities.wildcardToRegexString("*"));
        assertEquals(".", StringUtilities.wildcardToRegexString("?"));

        // Combination of literals and wildcards
        assertEquals("a.*b.c", StringUtilities.wildcardToRegexString("a*b?c"));

        // No wildcards – ensure regex meta‑characters are escaped
        assertEquals("file\\.txt", StringUtilities.wildcardToRegexString("file.txt"));
        assertEquals("data\\[\\]\\.log", StringUtilities.wildcardToRegexString("data[].log"));

        // Mixed wildcards and escaped characters
        assertEquals("path\\/to\\/.*\\.java", StringUtilities.wildcardToRegexString("path/to/*.java"));
        assertEquals("user_\\d+\\.profile", StringUtilities.wildcardToRegexString("user_?.profile"));

        // Empty and null handling
        assertEquals("", StringUtilities.wildcardToRegexString(""));
        assertNull(StringUtilities.wildcardToRegexString(null));
    }
}
