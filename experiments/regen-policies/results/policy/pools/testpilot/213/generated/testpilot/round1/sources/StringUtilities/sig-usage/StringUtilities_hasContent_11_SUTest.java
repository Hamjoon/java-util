package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SUTest {

    @Test
    public void testHasContent() {
        // Null and empty strings should have no content
        assertFalse(StringUtilities.hasContent(null));
        assertFalse(StringUtilities.hasContent(""));
        
        // Strings that contain only whitespace characters should have no content
        assertFalse(StringUtilities.hasContent("   "));
        assertFalse(StringUtilities.hasContent("\t\n\r"));
        assertFalse(StringUtilities.hasContent(" \u2003 ")); // EM SPACE
        
        // Strings that contain any non‑whitespace character should be reported as having content
        assertTrue(StringUtilities.hasContent("a"));
        assertTrue(StringUtilities.hasContent(" text "));
        assertTrue(StringUtilities.hasContent("0"));
        assertTrue(StringUtilities.hasContent("\u00A0x")); // non‑breaking space + char
    }
}
