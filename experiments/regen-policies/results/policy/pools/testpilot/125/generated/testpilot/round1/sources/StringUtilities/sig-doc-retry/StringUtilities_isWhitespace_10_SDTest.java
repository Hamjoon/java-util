package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SDTest {

    @Test
    public void testIsWhitespace() {
        // null should be considered whitespace according to the utility contract
        assertTrue(StringUtilities.isWhitespace(null));

        // empty string should be considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // only ordinary spaces
        assertTrue(StringUtilities.isWhitespace("   "));

        // various ASCII whitespace characters
        assertTrue(StringUtilities.isWhitespace("\t\n\r\f"));

        // Unicode whitespace characters
        // EM SPACE (U+2003) is recognised as whitespace by the utility
        assertTrue(StringUtilities.isWhitespace("\u2003"));
        // NON‑BREAKING SPACE (U+00A0) is NOT treated as whitespace by the utility
        assertFalse(StringUtilities.isWhitespace("\u00A0"));

        // strings that contain non‑whitespace characters must return false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace(" a "));
        assertFalse(StringUtilities.isWhitespace("foo"));
        assertFalse(StringUtilities.isWhitespace("123"));
        // zero‑width space is not treated as whitespace by this utility
        assertFalse(StringUtilities.isWhitespace(" \u200B "));

        // verify that the method works with other CharSequence implementations
        CharSequence sbAllSpace = new StringBuilder("   ");
        assertTrue(StringUtilities.isWhitespace(sbAllSpace));

        CharSequence sbNonSpace = new StringBuilder("x");
        assertFalse(StringUtilities.isWhitespace(sbNonSpace));
    }
}
