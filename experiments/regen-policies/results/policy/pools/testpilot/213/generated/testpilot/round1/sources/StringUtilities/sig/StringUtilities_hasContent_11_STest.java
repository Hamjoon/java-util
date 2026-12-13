package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_STest {

    @Test
    public void testHasContent() {
        // Null and empty strings should have no content
        assertFalse("null should return false", StringUtilities.hasContent(null));
        assertFalse("empty string should return false", StringUtilities.hasContent(""));

        // Strings that contain only whitespace should be considered empty
        assertFalse("whitespace only should return false", StringUtilities.hasContent("   "));
        assertFalse("tab and newline only should return false", StringUtilities.hasContent("\t\n"));

        // Strings with any non‑whitespace character should have content
        assertTrue("single character should return true", StringUtilities.hasContent("x"));
        assertTrue("character surrounded by spaces should return true", StringUtilities.hasContent("  x  "));
    }
}
