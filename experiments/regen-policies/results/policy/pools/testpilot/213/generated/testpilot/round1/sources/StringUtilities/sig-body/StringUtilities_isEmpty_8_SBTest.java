package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty (as per the implementation that delegates to isWhitespace)
        assertTrue("null CharSequence should be empty", StringUtilities.isEmpty(null));

        // Empty string should be empty
        assertTrue("Empty string should be empty", StringUtilities.isEmpty(""));

        // String containing only whitespace characters should be empty
        assertTrue("Whitespace-only string should be empty", StringUtilities.isEmpty("   "));
        assertTrue("Tab and newline only string should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty, non‑whitespace strings should not be empty
        assertFalse("String with non‑whitespace characters should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("String with mixed characters should not be empty", StringUtilities.isEmpty(" a b "));
        assertFalse("String with punctuation should not be empty", StringUtilities.isEmpty("!@#"));
    }
}
