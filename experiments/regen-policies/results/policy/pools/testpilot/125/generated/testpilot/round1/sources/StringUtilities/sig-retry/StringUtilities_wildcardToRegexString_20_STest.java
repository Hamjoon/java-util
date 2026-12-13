package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_STest {

    /**
     * The current implementation of {@code StringUtilities.wildcardToRegexString}
     * does not accept {@code null} and throws a {@link NullPointerException}.
     * This test verifies that behaviour.
     */
    @Test(expected = NullPointerException.class)
    public void testWildcardToRegexString_NullInput() {
        // Should throw NPE because the method does not handle null arguments.
        StringUtilities.wildcardToRegexString(null);
    }

    /**
     * Tests the conversion of various wildcard patterns to their equivalent
     * regular‑expression strings.
     */
    @Test
    public void testWildcardToRegexString_ValidInputs() {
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
        // Input literal: "c:\path\*"
        // Expected regex: "c:\\\\path\\\\.*"
        assertEquals("c:\\\\path\\\\.*", StringUtilities.wildcardToRegexString("c:\\path\\*"));
    }
}
