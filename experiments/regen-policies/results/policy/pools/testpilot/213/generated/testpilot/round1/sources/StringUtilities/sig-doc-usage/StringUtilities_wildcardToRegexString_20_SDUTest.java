package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SDUTest {

    @Test
    public void testWildcardToRegexString() {
        // basic wildcard conversion
        assertEquals("^.*\\.txt$", StringUtilities.wildcardToRegexString("*.txt"));

        // mix of ? and * with literal dot that must be escaped
        assertEquals("^file.\\..*$", StringUtilities.wildcardToRegexString("file?.*"));

        // characters that are special in regex must be escaped
        assertEquals("^a\\$b$", StringUtilities.wildcardToRegexString("a$b"));
        assertEquals("^\\^start$", StringUtilities.wildcardToRegexString("^start"));
        assertEquals("^c:\\\\path\\\\.*$", StringUtilities.wildcardToRegexString("c:\\path\\*"));

        // edge cases: empty string, only wildcards
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // null input should throw NullPointerException
        try {
            StringUtilities.wildcardToRegexString(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException ignored) {
            // expected behavior
        }
    }
}
