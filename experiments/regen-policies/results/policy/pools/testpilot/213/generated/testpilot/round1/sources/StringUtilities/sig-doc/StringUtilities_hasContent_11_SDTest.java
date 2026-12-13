package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SDTest {

    @Test
    public void testHasContent() {
        // Null input should be false
        assertFalse("null should have no content", StringUtilities.hasContent(null));

        // Empty string should be false
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));

        // Whitespace‑only strings should be false
        assertFalse("space only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should have no content", StringUtilities.hasContent("\t\n\r"));
        assertFalse("mixed whitespace should have no content", StringUtilities.hasContent(" \t \n "));

        // Strings containing at least one non‑whitespace character should be true
        assertTrue("single letter should have content", StringUtilities.hasContent("a"));
        assertTrue("letter with surrounding spaces should have content", StringUtilities.hasContent("  a  "));
        assertTrue("numeric character should have content", StringUtilities.hasContent("0"));
        assertTrue("Unicode characters should have content", StringUtilities.hasContent("中文"));
        assertTrue("punctuation should have content", StringUtilities.hasContent("!@#"));
        assertTrue("string with non‑breaking space (U+00A0) should have content", 
                   StringUtilities.hasContent("\u00A0x"));
    }
}
