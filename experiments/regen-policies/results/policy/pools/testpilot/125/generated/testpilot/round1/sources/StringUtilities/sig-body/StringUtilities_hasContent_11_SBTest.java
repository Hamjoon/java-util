package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SBTest {

    @Test
    public void testHasContent() {
        // Null and empty strings should be considered as having no content
        assertFalse("null should have no content", StringUtilities.hasContent(null));
        assertFalse("empty string should have no content", StringUtilities.hasContent(""));
        
        // Strings that consist only of whitespace characters should be considered as having no content
        assertFalse("spaces only should have no content", StringUtilities.hasContent("   "));
        assertFalse("tabs and newlines only should have no content", StringUtilities.hasContent("\t\n\r"));
        
        // Strings that contain any non‑whitespace character should be considered as having content
        assertTrue("single non‑whitespace character should have content", StringUtilities.hasContent("a"));
        assertTrue("string with surrounding whitespace should have content", StringUtilities.hasContent("  a  "));
        assertTrue("numeric character should have content", StringUtilities.hasContent("0"));
        assertTrue("word should have content", StringUtilities.hasContent("false"));
    }
}
