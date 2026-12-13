package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SBTest {

    @Test
    public void testHasContent() {
        // Null input should be considered as having no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should have no content
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Strings that consist only of whitespace characters should have no content
        assertFalse("space only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should have no content", StringUtilities.hasContent("\t\n\r"));
        assertFalse("Unicode whitespace only should have no content", StringUtilities.hasContent("\u2003\u3000"));

        // Strings that contain at least one non‑whitespace character should have content
        assertTrue("single letter should have content", StringUtilities.hasContent("a"));
        assertTrue("letter surrounded by spaces should have content", StringUtilities.hasContent(" a "));
        assertTrue("numeric character should have content", StringUtilities.hasContent("0"));
        assertTrue("mixed whitespace and non‑whitespace should have content", StringUtilities.hasContent("\tHello\n"));
        assertTrue("Unicode non‑whitespace should have content", StringUtilities.hasContent("\u00A9"));
    }
}
