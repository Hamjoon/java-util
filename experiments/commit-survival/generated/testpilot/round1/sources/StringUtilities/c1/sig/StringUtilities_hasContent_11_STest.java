package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hasContent_11_STest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should return false", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content
        assertFalse("empty string should return false", StringUtilities.hasContent(""));

        // String containing only whitespace (spaces, tabs, newlines) should be considered as having no content
        assertFalse("whitespace only should return false", StringUtilities.hasContent("   "));
        assertFalse("tab only should return false", StringUtilities.hasContent("\t"));
        assertFalse("newline only should return false", StringUtilities.hasContent("\n"));
        assertFalse("mixed whitespace should return false", StringUtilities.hasContent(" \t\n "));

        // Strings with at least one non‑whitespace character should be considered as having content
        assertTrue("single character should return true", StringUtilities.hasContent("a"));
        assertTrue("string with leading/trailing spaces should return true", StringUtilities.hasContent("  hello  "));
        assertTrue("string with internal whitespace should return true", StringUtilities.hasContent("foo bar"));
        assertTrue("string with Unicode characters should return true", StringUtilities.hasContent("✓"));
    }
}
