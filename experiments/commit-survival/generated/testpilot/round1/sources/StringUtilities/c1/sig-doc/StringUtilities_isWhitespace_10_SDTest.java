package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isWhitespace_10_SDTest {

    @Test
    public void testIsWhitespace() {
        // null should be considered whitespace
        assertTrue("null should be whitespace", StringUtilities.isWhitespace(null));

        // Empty string should be considered whitespace
        assertTrue("empty string should be whitespace", StringUtilities.isWhitespace(""));

        // Strings containing only various whitespace characters
        assertTrue("spaces only", StringUtilities.isWhitespace("   "));
        assertTrue("tabs and newlines only", StringUtilities.isWhitespace("\t\n\r\f"));
        assertTrue("mixed whitespace", StringUtilities.isWhitespace(" \t \n\r\f "));

        // Strings that contain at least one non‑whitespace character must return false
        assertFalse("single non‑whitespace character", StringUtilities.isWhitespace("a"));
        assertFalse("mixed whitespace and non‑whitespace", StringUtilities.isWhitespace(" \t a"));
        assertFalse("regular word", StringUtilities.isWhitespace("hello world"));

        // CharSequence implementations other than String
        CharSequence sbWhitespace = new StringBuilder("   \t\n");
        CharSequence sbNonWhitespace = new StringBuilder("abc");
        assertTrue("StringBuilder with only whitespace", StringUtilities.isWhitespace(sbWhitespace));
        assertFalse("StringBuilder with non‑whitespace", StringUtilities.isWhitespace(sbNonWhitespace));
    }
}
