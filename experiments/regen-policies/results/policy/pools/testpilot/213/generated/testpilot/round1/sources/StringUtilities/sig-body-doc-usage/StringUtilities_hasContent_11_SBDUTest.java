package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SBDUTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should be considered as having no content
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be considered as having no content
        assertFalse("spaces only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tabs and newlines only should have no content", StringUtilities.hasContent("\t\n\r"));

        // Strings that contain at least one non‑whitespace character should have content
        assertTrue("simple word should have content", StringUtilities.hasContent("text"));
        assertTrue("word with surrounding whitespace should have content", StringUtilities.hasContent("  text  "));
        assertTrue("unicode non‑whitespace character should have content", StringUtilities.hasContent("\u00A0x")); // non‑breaking space + char
    }
}
