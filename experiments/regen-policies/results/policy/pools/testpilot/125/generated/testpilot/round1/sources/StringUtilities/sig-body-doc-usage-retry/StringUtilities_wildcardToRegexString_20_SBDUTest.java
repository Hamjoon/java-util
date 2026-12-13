package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_wildcardToRegexString_20_SBDUTest {

    @Test
    public void testWildcardToRegexString() {
        // Simple wildcard *
        assertEquals("^.*\\.txt$", StringUtilities.wildcardToRegexString("*.txt"));

        // Single character wildcard ?
        // The '.' in the original string must be escaped.
        assertEquals("^file.\\.java$", StringUtilities.wildcardToRegexString("file?.java"));

        // Escaping of regex meta‑characters [ and ]
        assertEquals("^data\\[0\\]\\.csv$", StringUtilities.wildcardToRegexString("data[0].csv"));

        // Combination of escaped backslash, * and ?, plus a dot that needs escaping
        // Input: backup\*?.zip  (note: the backslash is a literal backslash)
        // Expected: ^backup\\.*.\.zip$
        assertEquals("^backup\\\\.*.\\.zip$", StringUtilities.wildcardToRegexString("backup\\*?.zip"));

        // Empty string should produce a regex that matches only the empty string
        assertEquals("^$", StringUtilities.wildcardToRegexString(""));
    }
}
