package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SBDUTest {

    @Test
    public void testIsWhitespace() {
        // null is considered whitespace
        assertTrue(StringUtilities.isWhitespace(null));

        // empty string is considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // only space characters
        assertTrue(StringUtilities.isWhitespace("   "));

        // various Unicode whitespace characters
        assertTrue(StringUtilities.isWhitespace("\t\n\r\f"));

        // mixed whitespace characters
        assertTrue(StringUtilities.isWhitespace(" \t \n "));

        // whitespace only using a mutable CharSequence (StringBuilder)
        assertTrue(StringUtilities.isWhitespace(new StringBuilder("  \t")));

        // a single non‑whitespace character
        assertFalse(StringUtilities.isWhitespace("a"));

        // mixture of whitespace and non‑whitespace characters
        assertFalse(StringUtilities.isWhitespace(" a "));
        assertFalse(StringUtilities.isWhitespace("foo"));
        assertFalse(StringUtilities.isWhitespace(new StringBuilder("bar ")));
    }
}
