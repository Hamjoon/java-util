package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link StringUtilities#hasContent(String)}.
 */
public class StringUtilities_hasContent_11_SBDTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content.
        assertFalse("null should return false", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content.
        assertFalse("empty string should return false", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be considered as having no content.
        assertFalse("space only should return false", StringUtilities.hasContent(" "));
        assertFalse("tab only should return false", StringUtilities.hasContent("\t"));
        assertFalse("newline only should return false", StringUtilities.hasContent("\n"));
        assertFalse("mixed whitespace should return false", StringUtilities.hasContent(" \t\n\r"));

        // Strings that contain at least one non‑whitespace character should return true.
        assertTrue("single non‑whitespace character", StringUtilities.hasContent("a"));
        assertTrue("leading whitespace with content", StringUtilities.hasContent("  abc"));
        assertTrue("trailing whitespace with content", StringUtilities.hasContent("xyz  "));
        assertTrue("embedded whitespace with content", StringUtilities.hasContent("foo bar"));
        assertTrue("unicode non‑whitespace character", StringUtilities.hasContent("\u2603")); // snowman

        // Using Hamcrest for a more expressive assertion.
        assertThat("String with content should be true",
                StringUtilities.hasContent("content"), Matchers.is(true));
    }
}
