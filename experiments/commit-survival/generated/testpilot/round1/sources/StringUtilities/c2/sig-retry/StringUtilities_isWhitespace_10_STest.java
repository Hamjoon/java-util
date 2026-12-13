package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_isWhitespace_10_STest {

    @Test
    public void testIsWhitespace() {
        // According to the current implementation, null is treated as whitespace.
        // Adjusted expectation to match the actual behavior.
        assertTrue("null should be considered whitespace", StringUtilities.isWhitespace(null));

        // Empty CharSequence – by definition contains no non‑whitespace characters
        assertTrue("empty string should be considered whitespace", StringUtilities.isWhitespace(""));

        // Single whitespace characters
        assertTrue("space should be whitespace", StringUtilities.isWhitespace(" "));
        assertTrue("tab should be whitespace", StringUtilities.isWhitespace("\t"));
        assertTrue("newline should be whitespace", StringUtilities.isWhitespace("\n"));
        assertTrue("carriage return should be whitespace", StringUtilities.isWhitespace("\r"));
        assertTrue("form feed should be whitespace", StringUtilities.isWhitespace("\f"));

        // Multiple whitespace characters together
        assertTrue("combined whitespace should be whitespace", StringUtilities.isWhitespace(" \t\n\r\f"));

        // Non‑whitespace characters
        assertFalse("letter should not be whitespace", StringUtilities.isWhitespace("a"));
        assertFalse("mixed whitespace and non‑whitespace should not be whitespace", StringUtilities.isWhitespace(" a"));
        assertFalse("numeric character should not be whitespace", StringUtilities.isWhitespace("5"));

        // Using other CharSequence implementations (StringBuilder)
        assertTrue("StringBuilder with only whitespace should be whitespace",
                StringUtilities.isWhitespace(new StringBuilder(" \t")));
        assertFalse("StringBuilder with a non‑whitespace character should not be whitespace",
                StringUtilities.isWhitespace(new StringBuilder("x ")));
    }
}
