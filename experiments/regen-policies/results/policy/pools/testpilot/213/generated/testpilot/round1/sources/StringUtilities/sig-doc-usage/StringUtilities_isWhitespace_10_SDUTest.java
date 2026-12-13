package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_SDUTest {

    @Test
    public void testIsWhitespace() {
        // null and empty strings are considered whitespace
        assertTrue(StringUtilities.isWhitespace(null));
        assertTrue(StringUtilities.isWhitespace(""));

        // strings that contain only standard whitespace characters
        assertTrue(StringUtilities.isWhitespace("   "));
        assertTrue(StringUtilities.isWhitespace("\t\n\r\f"));
        assertTrue(StringUtilities.isWhitespace("\u2003")); // em‑space

        // CharSequence implementations other than String
        assertTrue(StringUtilities.isWhitespace(new StringBuilder(" \t ")));
        assertTrue(StringUtilities.isWhitespace(new StringBuffer("\n\r")));

        // strings that contain at least one non‑whitespace character must return false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace(" a "));
        assertFalse(StringUtilities.isWhitespace("foo\t"));
        assertFalse(StringUtilities.isWhitespace("\u00A0")); // non‑breaking space is not treated as whitespace by this utility
    }
}
