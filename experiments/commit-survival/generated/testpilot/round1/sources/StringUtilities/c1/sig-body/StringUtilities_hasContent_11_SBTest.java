package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SBTest {

    @Test
    public void testHasContent() {
        // Null input – should be treated as having no content.
        assertFalse(StringUtilities.hasContent(null));

        // Empty string – no content.
        assertFalse(StringUtilities.hasContent(""));

        // Whitespace‑only strings – no content.
        assertFalse(StringUtilities.hasContent(" "));
        assertFalse(StringUtilities.hasContent("\t"));
        assertFalse(StringUtilities.hasContent("\n"));
        assertFalse(StringUtilities.hasContent(" \t \n "));

        // Strings that contain at least one non‑whitespace character – should have content.
        assertTrue(StringUtilities.hasContent("a"));
        assertTrue(StringUtilities.hasContent(" abc "));
        assertTrue(StringUtilities.hasContent("0"));
        assertTrue(StringUtilities.hasContent("!@#"));
        assertTrue(StringUtilities.hasContent("   x   "));
    }
}
