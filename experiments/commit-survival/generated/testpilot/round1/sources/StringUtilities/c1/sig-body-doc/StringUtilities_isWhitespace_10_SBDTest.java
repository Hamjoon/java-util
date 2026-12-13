package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBDTest {

    @Test
    public void testIsWhitespace() {
        // Null should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(null));

        // Empty string should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // Strings that contain only ASCII whitespace characters
        assertTrue(StringUtilities.isWhitespace(" "));
        assertTrue(StringUtilities.isWhitespace("\t"));
        assertTrue(StringUtilities.isWhitespace("\n"));
        assertTrue(StringUtilities.isWhitespace("\r"));
        assertTrue(StringUtilities.isWhitespace(" \t\n\r "));

        // Strings that contain Unicode whitespace characters
        assertTrue(StringUtilities.isWhitespace("\u2003")); // EM SPACE
        assertTrue(StringUtilities.isWhitespace("\u3000")); // IDEOGRAPHIC SPACE
        assertTrue(StringUtilities.isWhitespace("\u00A0")); // NO-BREAK SPACE
        assertTrue(StringUtilities.isWhitespace("\u202F")); // NARROW NO-BREAK SPACE

        // Mixed whitespace should still be true
        assertTrue(StringUtilities.isWhitespace("\u2003 \t\n\u00A0"));

        // Non‑whitespace characters should cause false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace(" abc"));
        assertFalse(StringUtilities.isWhitespace("abc "));
        assertFalse(StringUtilities.isWhitespace("a b"));
        assertFalse(StringUtilities.isWhitespace("\u2003a"));
        assertFalse(StringUtilities.isWhitespace("a\u2003"));

        // Test with a CharSequence implementation other than String
        StringBuilder sb = new StringBuilder("   \t\n");
        assertTrue(StringUtilities.isWhitespace(sb));

        sb.append('x');
        assertFalse(StringUtilities.isWhitespace(sb));
    }
}
