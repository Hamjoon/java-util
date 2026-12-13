package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_hasContent_11_SUTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be considered as having no content
        assertFalse("whitespace only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should have no content", StringUtilities.hasContent("\t\n\r"));

        // Strings with at least one non‑whitespace character should have content
        assertTrue("simple text should have content", StringUtilities.hasContent("text"));
        assertTrue("text with surrounding whitespace should have content", StringUtilities.hasContent("  text  "));
        assertTrue("unicode characters should be recognized as content", StringUtilities.hasContent("✓"));

        // Using Hamcrest for an additional style check
        assertThat("hamcrest true check", StringUtilities.hasContent("hello"), Matchers.is(true));
        assertThat("hamcrest false check", StringUtilities.hasContent("   "), Matchers.is(false));
    }
}
