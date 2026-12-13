package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class StringUtilities_wildcardToRegexString_20_SDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard '*'
        assertEquals(".*", StringUtilities.wildcardToRegexString("*"));

        // Simple wildcard '?'
        assertEquals(".", StringUtilities.wildcardToRegexString("?"));

        // Mixed literal and wildcard, with a dot that must be escaped
        assertEquals("file.*\\.txt", StringUtilities.wildcardToRegexString("file*.txt"));

        // Two '?' wildcards
        assertEquals("data..\\.csv", StringUtilities.wildcardToRegexString("data??.csv"));

        // Characters that are regex meta‑characters must be escaped,
        // '?' becomes '.', '*' becomes '.*'
        assertEquals("a\\+b.\\.c.*", StringUtilities.wildcardToRegexString("a+b?.c*"));

        // Verify that the generated regex actually matches expected strings
        String regex = StringUtilities.wildcardToRegexString("log_??.log");
        assertTrue(Pattern.matches(regex, "log_01.log"));
        assertTrue(Pattern.matches(regex, "log_AB.log"));
        assertFalse(Pattern.matches(regex, "log_123.log"));
        assertFalse(Pattern.matches(regex, "log_.log"));
    }
}
