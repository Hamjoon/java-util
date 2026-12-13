package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple literal, no wildcards or special characters
        assertEquals("^abc$", StringUtilities.wildcardToRegexString("abc"));

        // Single asterisk wildcard should become ".*"
        assertEquals("^a.*c$", StringUtilities.wildcardToRegexString("a*c"));

        // Single question‑mark wildcard should become "."
        assertEquals("^.b.$", StringUtilities.wildcardToRegexString("?b?"));

        // Question‑mark plus a literal dot that must be escaped
        assertEquals("^file.\\.txt$", StringUtilities.wildcardToRegexString("file?.txt"));

        // Brackets and a dot that must be escaped; asterisk after the dot
        assertEquals("^data\\[0\\]\\..*$", StringUtilities.wildcardToRegexString("data[0].*"));

        // Two wildcards separated by a literal dot
        assertEquals("^.*\\..*$", StringUtilities.wildcardToRegexString("*.*"));

        // Parentheses are special regex characters and must be escaped
        assertEquals("^a\\(b\\)c$", StringUtilities.wildcardToRegexString("a(b)c"));

        // Backslash itself must be escaped in the resulting regex
        assertEquals("^a\\\\b$", StringUtilities.wildcardToRegexString("a\\b"));
    }
}
