package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    @Test
    public void testWildcardToRegexString() {
        // Null input should return null
        assertNull(StringUtilities.wildcardToRegexString(null));

        // Empty string stays empty
        assertEquals("", StringUtilities.wildcardToRegexString(""));

        // Simple wildcards
        assertEquals(".*", StringUtilities.wildcardToRegexString("*"));
        assertEquals(".", StringUtilities.wildcardToRegexString("?"));

        // Mixed wildcards with literal characters that need escaping
        assertEquals("file.\\.txt", StringUtilities.wildcardToRegexString("file?.txt"));
        assertEquals("data.*2021.\\.csv", StringUtilities.wildcardToRegexString("data*2021?.csv"));
        assertEquals("a\\+b", StringUtilities.wildcardToRegexString("a+b"));
        assertEquals("\\(test\\).*", StringUtilities.wildcardToRegexString("(test)*"));

        // Windows style path with back‑slashes
        // Input literal: "c:\\path\\*"
        // Expected regex: "c:\\\\path\\\\.*"
        assertEquals("c:\\\\path\\\\.*", StringUtilities.wildcardToRegexString("c:\\path\\*"));
    }
}
