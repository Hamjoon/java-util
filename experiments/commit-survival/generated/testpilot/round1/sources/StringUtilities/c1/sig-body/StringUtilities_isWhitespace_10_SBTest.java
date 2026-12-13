package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // Only ASCII whitespace characters
        assertTrue(StringUtilities.isWhitespace("   "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r\f"));

        // Unicode whitespace characters (EM SPACE, THIN SPACE)
        assertTrue(StringUtilities.isWhitespace("\u2003\u2009"));

        // A mutable CharSequence (StringBuilder) containing only whitespace
        assertTrue(StringUtilities.isWhitespace(new StringBuilder(" \t")));

        // Any non‑whitespace character makes the whole sequence non‑whitespace
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace("  a  "));
        assertFalse(StringUtilities.isWhitespace("123"));
        assertFalse(StringUtilities.isWhitespace(" \u2003b"));
    }
}
