package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SDTest {

    @Test
    public void testHasContent() {
        // Null input should return false
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should return false
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings should return false
        assertFalse("space only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should have no content", StringUtilities.hasContent("\t\n\r"));

        // Strings containing at least one non‑whitespace character should return true
        assertTrue("\"a\" should have content", StringUtilities.hasContent("a"));
        assertTrue("\" a \" should have content", StringUtilities.hasContent(" a "));
        assertTrue("\"0\" should have content", StringUtilities.hasContent("0"));
        assertTrue("\"false\" should have content", StringUtilities.hasContent("false"));
        assertTrue("\"\\u00A0x\" (non‑breaking space + char) should have content",
                StringUtilities.hasContent("\u00A0x"));
    }
}
