package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence should be considered whitespace
        assertTrue("Empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Strings that contain only whitespace characters should return true
        assertTrue("Spaces only", StringUtilities.isWhitespace("   "));
        assertTrue("Tabs, newlines, carriage returns", StringUtilities.isWhitespace("\t\n\r"));
        assertTrue("Mixed whitespace characters", StringUtilities.isWhitespace(" \t\n\r "));

        // Strings that contain any non‑whitespace character should return false
        assertFalse("Contains a letter", StringUtilities.isWhitespace(" a "));
        assertFalse("Contains digits", StringUtilities.isWhitespace("123"));
        assertFalse("Mixed whitespace and non‑whitespace", StringUtilities.isWhitespace(" \tX\n "));

        // Verify that other CharSequence implementations behave the same
        assertTrue("StringBuilder with only spaces", StringUtilities.isWhitespace(new StringBuilder("   ")));
        assertFalse("StringBuilder with a non‑whitespace character", StringUtilities.isWhitespace(new StringBuilder("a ")));
    }
}
