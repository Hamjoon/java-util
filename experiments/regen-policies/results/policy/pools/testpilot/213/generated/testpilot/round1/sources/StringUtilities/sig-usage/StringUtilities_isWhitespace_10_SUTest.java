package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SUTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence should be considered whitespace
        assertTrue("Empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Strings that consist solely of whitespace characters
        assertTrue("Single space", StringUtilities.isWhitespace(" "));
        assertTrue("Tab character", StringUtilities.isWhitespace("\t"));
        assertTrue("Newline character", StringUtilities.isWhitespace("\n"));
        assertTrue("Carriage return", StringUtilities.isWhitespace("\r"));
        assertTrue("Form feed", StringUtilities.isWhitespace("\f"));
        assertTrue("Mixed whitespace", StringUtilities.isWhitespace(" \t\n\r\f"));

        // CharSequence implementation other than String
        StringBuilder sb = new StringBuilder(" \t\n");
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(sb));

        // Strings that contain non‑whitespace characters should return false
        assertFalse("Single non‑whitespace character", StringUtilities.isWhitespace("a"));
        assertFalse("Whitespace followed by non‑whitespace", StringUtilities.isWhitespace(" a"));
        assertFalse("Non‑whitespace followed by whitespace", StringUtilities.isWhitespace("a "));
        assertFalse("Mixed content", StringUtilities.isWhitespace(" \ta\nb"));

        // Verify that a CharSequence with length zero (e.g., new StringBuilder()) is whitespace
        assertTrue("Empty StringBuilder should be whitespace", StringUtilities.isWhitespace(new StringBuilder()));
    }
}
