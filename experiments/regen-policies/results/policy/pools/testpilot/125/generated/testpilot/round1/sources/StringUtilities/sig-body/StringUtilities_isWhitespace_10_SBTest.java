package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // Only standard whitespace characters
        assertTrue(StringUtilities.isWhitespace("   "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r\f"));
        assertTrue(StringUtilities.isWhitespace(new StringBuilder(" \t\n")));

        // Presence of any non‑whitespace character should cause false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace("  a  "));
        assertFalse(StringUtilities.isWhitespace("\u00A0")); // non‑breaking space is NOT considered whitespace by Character.isWhitespace
    }
}
