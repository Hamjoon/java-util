package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_STest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence – should be considered whitespace (no non‑whitespace characters)
        assertTrue("Empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Simple ASCII whitespace characters
        assertTrue("Single space", StringUtilities.isWhitespace(" "));
        assertTrue("Tab character", StringUtilities.isWhitespace("\t"));
        assertTrue("Newline character", StringUtilities.isWhitespace("\n"));
        assertTrue("Carriage return", StringUtilities.isWhitespace("\r"));
        assertTrue("Form feed", StringUtilities.isWhitespace("\f"));

        // Multiple whitespace characters combined
        assertTrue("Mixed whitespace", StringUtilities.isWhitespace(" \t\n\r\f"));

        // Unicode whitespace (EM SPACE, U+2003)
        assertTrue("Unicode EM SPACE", StringUtilities.isWhitespace("\u2003"));

        // Non‑whitespace characters should return false
        assertFalse("Single letter", StringUtilities.isWhitespace("a"));
        assertFalse("Letter with trailing space", StringUtilities.isWhitespace("a "));
        assertFalse("Letter with leading space", StringUtilities.isWhitespace(" a"));
        assertFalse("Letter surrounded by whitespace", StringUtilities.isWhitespace(" a "));

        // CharSequence implementation other than String (StringBuilder)
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(new StringBuilder(" \t\n")));
        assertFalse("StringBuilder with non‑whitespace", StringUtilities.isWhitespace(new StringBuilder(" \t\nx")));

        // Verify that a null reference throws NullPointerException (as per typical contract)
        try {
            StringUtilities.isWhitespace(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
