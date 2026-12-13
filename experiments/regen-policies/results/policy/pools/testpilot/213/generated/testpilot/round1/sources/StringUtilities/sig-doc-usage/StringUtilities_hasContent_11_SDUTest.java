package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SDUTest {

    @Test
    public void testHasContent() {
        // Null, empty and whitespace‑only strings should return false
        assertFalse("null should have no content", StringUtilities.hasContent(null));
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));
        assertFalse("spaces only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should have no content", StringUtilities.hasContent("\t\n"));

        // Strings containing any non‑whitespace character should return true
        assertTrue("\"text\" should have content", StringUtilities.hasContent("text"));
        assertTrue("\"  a  \" should have content", StringUtilities.hasContent("  a  "));
        assertTrue("\"0\" should have content", StringUtilities.hasContent("0"));
        assertTrue("\"\\u00A0\" (non‑breaking space) should have content", StringUtilities.hasContent("\u00A0"));
    }
}
