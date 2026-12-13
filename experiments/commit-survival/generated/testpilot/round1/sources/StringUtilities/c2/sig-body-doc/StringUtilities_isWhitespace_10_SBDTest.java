package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBDTest {

    @Test
    public void testIsWhitespace() {
        // Null should be considered whitespace (as per method contract)
        assertTrue("null should be treated as whitespace", StringUtilities.isWhitespace(null));

        // Empty CharSequence should be considered whitespace
        assertTrue("empty string should be treated as whitespace", StringUtilities.isWhitespace(""));

        // Various whitespace-only strings
        assertTrue("single space", StringUtilities.isWhitespace(" "));
        assertTrue("multiple spaces", StringUtilities.isWhitespace("   "));
        assertTrue("tab character", StringUtilities.isWhitespace("\t"));
        assertTrue("newline character", StringUtilities.isWhitespace("\n"));
        assertTrue("carriage return", StringUtilities.isWhitespace("\r"));
        assertTrue("mixed whitespace", StringUtilities.isWhitespace(" \t\n\r  "));

        // Strings containing non‑whitespace characters should return false
        assertFalse("single letter", StringUtilities.isWhitespace("a"));
        assertFalse("letter with surrounding spaces", StringUtilities.isWhitespace(" a "));
        assertFalse("numeric characters", StringUtilities.isWhitespace("123"));
        assertFalse("punctuation", StringUtilities.isWhitespace("!@#"));
        assertFalse("unicode non‑whitespace", StringUtilities.isWhitespace("\u00A0")); // non‑breaking space is NOT whitespace per Character.isWhitespace

        // CharSequence implementation other than String (e.g., StringBuilder)
        StringBuilder sbWhitespace = new StringBuilder(" \t\n");
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(sbWhitespace));

        StringBuilder sbMixed = new StringBuilder(" \tX\n");
        assertFalse("StringBuilder with mixed content", StringUtilities.isWhitespace(sbMixed));
    }
}
