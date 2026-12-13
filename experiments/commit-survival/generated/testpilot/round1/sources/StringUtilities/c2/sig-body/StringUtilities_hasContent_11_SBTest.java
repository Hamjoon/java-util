package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StringUtilities#hasContent(String)}.
 */
public class StringUtilities_hasContent_11_SBTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content.
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string has no content.
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Strings that consist only of whitespace characters have no content.
        assertFalse("space only", StringUtilities.hasContent("   "));
        assertFalse("tab only", StringUtilities.hasContent("\t\t"));
        assertFalse("newline only", StringUtilities.hasContent("\n\r"));
        assertFalse("mixed whitespace", StringUtilities.hasContent(" \t\n\r  "));

        // Strings that contain at least one non‑whitespace character have content.
        assertTrue("single letter", StringUtilities.hasContent("a"));
        assertTrue("letter with surrounding spaces", StringUtilities.hasContent("  a  "));
        assertTrue("numeric characters", StringUtilities.hasContent("12345"));
        assertTrue("punctuation", StringUtilities.hasContent("!@#$%"));
        assertTrue("unicode characters", StringUtilities.hasContent("✓"));
        assertTrue("mixed whitespace and content", StringUtilities.hasContent("\tHello\n"));

        // Using Hamcrest for a more expressive assertion.
        assertThat("String with content should be true",
                StringUtilities.hasContent("content"), Matchers.is(true));
    }
}
