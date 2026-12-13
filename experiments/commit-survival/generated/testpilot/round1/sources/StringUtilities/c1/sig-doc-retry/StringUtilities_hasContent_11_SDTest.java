package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SDTest {

    @Test
    public void testHasContent() {
        // Null input
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings
        assertFalse("spaces only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tabs and newlines only should have no content", StringUtilities.hasContent("\t\n\r"));
        // NOTE: StringUtilities.hasContent treats a non‑breaking space as a visible character,
        // so it is considered to have content.
        assertTrue("Unicode non‑breaking space should have content", StringUtilities.hasContent("\u00A0"));

        // Strings that contain at least one non‑whitespace character
        assertTrue("single letter should have content", StringUtilities.hasContent("a"));
        assertTrue("letter surrounded by spaces should have content", StringUtilities.hasContent("  a  "));
        assertTrue("numeric character should have content", StringUtilities.hasContent("0"));
        assertTrue("Unicode non‑breaking character should have content", StringUtilities.hasContent("\u00A1"));
    }
}
