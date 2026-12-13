package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty (delegates to isWhitespace which treats null as empty)
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // String containing only whitespace characters should be considered empty
        assertTrue("whitespace-only string should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only string should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Strings containing non‑whitespace characters should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with mixed whitespace and characters should not be empty", StringUtilities.isEmpty(" a "));
        assertFalse("string with punctuation should not be empty", StringUtilities.isEmpty("!@#"));
    }
}
