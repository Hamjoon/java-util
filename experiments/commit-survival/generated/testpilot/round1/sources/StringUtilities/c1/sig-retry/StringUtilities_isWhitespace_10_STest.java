package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isWhitespace_10_STest {

    @Test
    public void testIsWhitespace() {
        // According to StringUtilities implementation, null is treated as whitespace
        assertTrue("null should be considered whitespace", StringUtilities.isWhitespace(null));

        // empty CharSequence is trivially whitespace
        assertTrue("empty string should be whitespace", StringUtilities.isWhitespace(""));

        // pure whitespace characters – space, tab, newline, carriage‑return, form‑feed
        assertTrue("string with spaces only", StringUtilities.isWhitespace("    "));
        assertTrue("string with tabs only", StringUtilities.isWhitespace("\t\t"));
        assertTrue("string with newlines only", StringUtilities.isWhitespace("\n\r\f"));
        assertTrue("mixed whitespace characters", StringUtilities.isWhitespace(" \t\n\r\f "));

        // non‑whitespace characters break the test
        assertFalse("string with a letter", StringUtilities.isWhitespace("a"));
        assertFalse("string with a digit", StringUtilities.isWhitespace("123"));
        assertFalse("string with punctuation", StringUtilities.isWhitespace("!@#"));
        assertFalse("mixed whitespace and non‑whitespace", StringUtilities.isWhitespace(" \tX\n"));

        // verify that other CharSequence implementations are handled correctly
        StringBuilder sb = new StringBuilder(" \t\n");
        assertTrue("StringBuilder containing only whitespace", StringUtilities.isWhitespace(sb));

        sb.append('Z');
        assertFalse("StringBuilder now contains a non‑whitespace character", StringUtilities.isWhitespace(sb));
    }
}
