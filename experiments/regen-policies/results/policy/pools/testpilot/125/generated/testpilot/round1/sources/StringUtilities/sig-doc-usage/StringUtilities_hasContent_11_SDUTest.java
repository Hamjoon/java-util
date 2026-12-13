package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_hasContent_11_SDUTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be considered as having no content
        assertFalse("spaces only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tabs only should have no content", StringUtilities.hasContent("\t\t"));
        assertFalse("newlines only should have no content", StringUtilities.hasContent("\n\r"));
        assertFalse("mixed whitespace should have no content", StringUtilities.hasContent(" \t \n "));

        // Strings containing any non‑whitespace character should have content
        assertTrue("simple word should have content", StringUtilities.hasContent("text"));
        assertTrue("word with surrounding spaces should have content", StringUtilities.hasContent("  text  "));
        assertTrue("word with tabs and newlines should have content", StringUtilities.hasContent("\t\ntext\r\n"));
        assertTrue("unicode characters should have content", StringUtilities.hasContent("✓"));
        assertTrue("numeric characters should have content", StringUtilities.hasContent("12345"));
    }
}
