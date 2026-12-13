package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isWhitespace_10_SBDTest {

    @Test
    public void testIsWhitespace() {
        // null and empty are considered whitespace
        assertTrue("null should be treated as whitespace", StringUtilities.isWhitespace(null));
        assertTrue("empty string should be treated as whitespace", StringUtilities.isWhitespace(""));

        // pure whitespace strings
        assertTrue("spaces only", StringUtilities.isWhitespace("   "));
        assertTrue("tab, newline, carriage‑return, form‑feed", StringUtilities.isWhitespace("\t\n\r\f"));
        assertTrue("Unicode EM SPACE (U+2003)", StringUtilities.isWhitespace("\u2003"));

        // non‑whitespace characters
        assertFalse("single non‑whitespace character", StringUtilities.isWhitespace("a"));
        assertFalse("mixed whitespace and non‑whitespace", StringUtilities.isWhitespace(" a "));
        assertFalse("non‑whitespace at the end", StringUtilities.isWhitespace("\t\nb"));

        // CharSequence implementations other than String
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(new StringBuilder(" \t")));
        assertFalse("StringBuilder with mixed content", StringUtilities.isWhitespace(new StringBuilder(" \ta")));

        // StringBuffer test
        assertTrue("StringBuffer with only whitespace", StringUtilities.isWhitespace(new java.lang.StringBuffer("\n\r ")));
        assertFalse("StringBuffer with mixed content", StringUtilities.isWhitespace(new java.lang.StringBuffer("x\n ")));
    }
}
