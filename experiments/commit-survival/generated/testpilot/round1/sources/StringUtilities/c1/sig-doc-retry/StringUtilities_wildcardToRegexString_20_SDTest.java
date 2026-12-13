package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

public class StringUtilities_wildcardToRegexString_20_SDTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard conversions (the implementation adds start (^) and end ($) anchors)
        assertEquals("^file.*\\.txt$", StringUtilities.wildcardToRegexString("file*.txt"));
        assertEquals("^data..\\.csv$", StringUtilities.wildcardToRegexString("data??.csv"));
        assertEquals("^.*$", StringUtilities.wildcardToRegexString("*"));
        assertEquals("^.$", StringUtilities.wildcardToRegexString("?"));

        // Characters that have special meaning in regex must be escaped
        assertEquals("^a\\.b\\+c\\*d$", StringUtilities.wildcardToRegexString("a.b+c*d"));

        // Verify that the produced regex actually matches the intended strings
        String regex = StringUtilities.wildcardToRegexString("log-???.log");
        assertTrue(Pattern.matches(regex, "log-123.log"));
        assertFalse(Pattern.matches(regex, "log-12.log"));
        assertFalse(Pattern.matches(regex, "log-1234.log"));

        // Null and empty input handling
        assertNull(StringUtilities.wildcardToRegexString(null));
        assertEquals("", StringUtilities.wildcardToRegexString(""));
    }
}
