package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcards
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Combination of literals and wildcards
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));
        assertEquals("^data.*2021$", StringUtilities.wildcardToRegexString("data*2021"));

        // Characters that must be escaped in a regex
        assertEquals("^a\\(b\\)c$", StringUtilities.wildcardToRegexString("a(b)c"));
        assertEquals("^a\\[bc\\]d$", StringUtilities.wildcardToRegexString("a[bc]d"));
        assertEquals("^a\\{b\\}c$", StringUtilities.wildcardToRegexString("a{b}c"));
        assertEquals("^a\\|b$", StringUtilities.wildcardToRegexString("a|b"));
        assertEquals("^a\\\\b$", StringUtilities.wildcardToRegexString("a\\b"));
        assertEquals("^a\\^b\\$$", StringUtilities.wildcardToRegexString("a^b$"));
        assertEquals("^a\\.b$", StringUtilities.wildcardToRegexString("a.b"));

        // Empty string should produce a regex that matches only the empty string
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));

        // Null input should result in a NullPointerException
        try {
            StringUtilities.wildcardToRegexString(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // test passes
        }
    }
}
