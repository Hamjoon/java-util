package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBDTest {

    @Test
    public void testIsWhitespace() {
        // null should be considered whitespace (as per implementation it treats null as length 0)
        assertTrue("null should be whitespace", StringUtilities.isWhitespace(null));

        // Empty string
        assertTrue("empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Simple ASCII whitespace
        assertTrue("space only", StringUtilities.isWhitespace("   "));
        assertTrue("tab and newline", StringUtilities.isWhitespace("\t\n\r"));

        // Unicode whitespace (EM SPACE, U+2003)
        assertTrue("unicode EM SPACE", StringUtilities.isWhitespace("\u2003"));

        // Mixed whitespace and non‑whitespace should be false
        assertFalse("single non‑whitespace character", StringUtilities.isWhitespace("a"));
        assertFalse("leading whitespace then non‑whitespace", StringUtilities.isWhitespace(" a"));
        assertFalse("trailing whitespace after non‑whitespace", StringUtilities.isWhitespace("a "));
        assertFalse("whitespace in the middle", StringUtilities.isWhitespace("a b"));
        assertFalse("multiple non‑whitespace characters", StringUtilities.isWhitespace("abc"));

        // Test with a CharSequence implementation other than String
        StringBuilder sbWhitespace = new StringBuilder(" \t\n");
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(sbWhitespace));

        StringBuilder sbMixed = new StringBuilder(" \tX\n");
        assertFalse("StringBuilder with mixed content", StringUtilities.isWhitespace(sbMixed));
    }
}
