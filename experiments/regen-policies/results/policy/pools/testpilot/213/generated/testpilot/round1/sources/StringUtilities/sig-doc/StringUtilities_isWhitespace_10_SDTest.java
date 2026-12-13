package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SDTest {

    @Test
    public void testIsWhitespace() {
        // Null and empty cases – should be true
        assertTrue(StringUtilities.isWhitespace(null));
        assertTrue(StringUtilities.isWhitespace(""));

        // Pure whitespace strings – should be true
        assertTrue(StringUtilities.isWhitespace("   "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r"));
        assertTrue(StringUtilities.isWhitespace("\u2003")); // EM SPACE, a Unicode whitespace

        // Whitespace only CharSequence (StringBuilder) – should be true
        assertTrue(StringUtilities.isWhitespace(new StringBuilder("   ")));

        // Non‑whitespace strings – should be false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace(" a "));
        assertFalse(StringUtilities.isWhitespace("abc"));
        assertFalse(StringUtilities.isWhitespace(new StringBuilder(" b ")));
    }
}
