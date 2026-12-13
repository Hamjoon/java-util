package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_hasContent_11_SBUTest {

    @Test
    public void testHasContent() {
        // Null input should be considered no content
        assertFalse(StringUtilities.hasContent(null));

        // Empty string should be considered no content
        assertFalse(StringUtilities.hasContent(""));

        // String with only spaces
        assertFalse(StringUtilities.hasContent("   "));

        // String with only tabs and newlines
        assertFalse(StringUtilities.hasContent("\t\n\r"));

        // String with a non‑whitespace character
        assertTrue(StringUtilities.hasContent("a"));

        // String with leading/trailing whitespace but containing content
        assertTrue(StringUtilities.hasContent("  hello  "));

        // String with Unicode whitespace characters (em space, en space)
        assertFalse(StringUtilities.hasContent("\u2003\u2002"));

        // String with mixed Unicode whitespace and a visible character
        assertTrue(StringUtilities.hasContent("\u2003x\u2002"));
    }
}
