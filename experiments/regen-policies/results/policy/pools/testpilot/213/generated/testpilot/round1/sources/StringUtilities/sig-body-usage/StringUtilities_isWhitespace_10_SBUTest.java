package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBUTest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence – should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // Only ASCII whitespace characters
        assertTrue(StringUtilities.isWhitespace(" \t\n\r\f"));

        // Unicode whitespace characters (EM SPACE, NO‑BREAK SPACE)
        assertTrue(StringUtilities.isWhitespace("\u2003\u00A0"));

        // Single non‑whitespace character
        assertFalse(StringUtilities.isWhitespace("a"));

        // Mixed whitespace and non‑whitespace characters
        assertFalse(StringUtilities.isWhitespace(" abc "));
        assertFalse(StringUtilities.isWhitespace(" \t\nx"));

        // Using a different CharSequence implementation (StringBuilder)
        StringBuilder sbAllWhite = new StringBuilder(" \n\r");
        assertTrue(StringUtilities.isWhitespace(sbAllWhite));

        StringBuilder sbMixed = new StringBuilder(" \n a");
        assertFalse(StringUtilities.isWhitespace(sbMixed));
    }
}
