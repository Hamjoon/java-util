package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence should be considered whitespace
        assertTrue("Empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Simple whitespace characters
        assertTrue("Single space should be whitespace", StringUtilities.isWhitespace(" "));
        assertTrue("Tab character should be whitespace", StringUtilities.isWhitespace("\t"));
        assertTrue("Newline character should be whitespace", StringUtilities.isWhitespace("\n"));
        assertTrue("Carriage return should be whitespace", StringUtilities.isWhitespace("\r"));
        assertTrue("Form feed should be whitespace", StringUtilities.isWhitespace("\f"));
        assertTrue("Mixed whitespace should be whitespace", StringUtilities.isWhitespace(" \t\n\r\f"));

        // Non‑whitespace characters break the check
        assertFalse("String with a letter should not be whitespace", StringUtilities.isWhitespace("a"));
        assertFalse("String with a digit should not be whitespace", StringUtilities.isWhitespace("5"));
        assertFalse("String with mixed whitespace and non‑whitespace should not be whitespace", StringUtilities.isWhitespace(" \t abc"));

        // Using a different CharSequence implementation (StringBuilder)
        StringBuilder sbAllWhitespace = new StringBuilder(" \t\n");
        assertTrue("StringBuilder containing only whitespace should be whitespace",
                StringUtilities.isWhitespace(sbAllWhitespace));

        StringBuilder sbMixed = new StringBuilder(" \tX");
        assertFalse("StringBuilder containing non‑whitespace should not be whitespace",
                StringUtilities.isWhitespace(sbMixed));
    }
}
