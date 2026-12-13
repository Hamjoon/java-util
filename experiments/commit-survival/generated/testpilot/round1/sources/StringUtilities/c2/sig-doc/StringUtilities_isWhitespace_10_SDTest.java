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
        // null is considered whitespace
        assertTrue(StringUtilities.isWhitespace(null));

        // empty string is considered whitespace
        assertTrue(StringUtilities.isWhitespace(""));

        // strings that contain only whitespace characters
        assertTrue(StringUtilities.isWhitespace(" "));
        assertTrue(StringUtilities.isWhitespace("\t"));
        assertTrue(StringUtilities.isWhitespace("\n"));
        assertTrue(StringUtilities.isWhitespace("\r\n"));
        assertTrue(StringUtilities.isWhitespace(" \t \n\r "));

        // strings that contain any non‑whitespace character should return false
        assertFalse(StringUtilities.isWhitespace("a"));
        assertFalse(StringUtilities.isWhitespace(" a"));
        assertFalse(StringUtilities.isWhitespace("a "));
        assertFalse(StringUtilities.isWhitespace("foo"));
        assertFalse(StringUtilities.isWhitespace("foo bar"));

        // verify that other CharSequence implementations behave the same
        assertTrue(StringUtilities.isWhitespace(new StringBuilder("   ")));
        assertFalse(StringUtilities.isWhitespace(new StringBuilder("  x ")));
    }
}
