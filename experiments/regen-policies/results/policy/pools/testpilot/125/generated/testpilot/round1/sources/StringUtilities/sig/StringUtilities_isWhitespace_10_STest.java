package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringUtilities#isWhitespace(CharSequence)}.
 */
public class StringUtilities_isWhitespace_10_STest {

    @Test
    public void testIsWhitespace() {
        // Empty CharSequence is considered whitespace
        assertTrue("Empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Simple ASCII whitespace characters
        assertTrue("Single space should be whitespace", StringUtilities.isWhitespace(" "));
        assertTrue("Tab, newline, carriage‑return and form‑feed should be whitespace",
                StringUtilities.isWhitespace("\t\n\r\f"));

        // Unicode whitespace (EM SPACE, U+2003)
        assertTrue("Unicode EM SPACE should be whitespace", StringUtilities.isWhitespace("\u2003"));

        // CharSequence implementation other than String (StringBuilder)
        assertTrue("StringBuilder containing only whitespace should be whitespace",
                StringUtilities.isWhitespace(new StringBuilder("  \t\n")));

        // Non‑whitespace characters
        assertFalse("Single non‑whitespace character should not be whitespace", StringUtilities.isWhitespace("a"));
        assertFalse("Mixed whitespace and non‑whitespace should not be whitespace", StringUtilities.isWhitespace(" a "));
        assertFalse("Numeric characters should not be whitespace", StringUtilities.isWhitespace("123"));
        assertFalse("StringBuilder containing a non‑whitespace character should not be whitespace",
                StringUtilities.isWhitespace(new StringBuilder("a ")));
    }
}
