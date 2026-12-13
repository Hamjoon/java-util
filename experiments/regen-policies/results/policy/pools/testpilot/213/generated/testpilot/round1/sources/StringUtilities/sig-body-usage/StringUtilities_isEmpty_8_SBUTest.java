package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBUTest {

    @Test
    public void testIsEmpty() {
        // null input should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty CharSequence
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));
        assertTrue("empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));

        // whitespace only
        assertTrue("spaces only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tabs and newlines only should be empty", StringUtilities.isEmpty("\t\n\r"));
        assertTrue("StringBuilder with spaces only should be empty", StringUtilities.isEmpty(new StringBuilder("  \t")));

        // non‑empty, non‑whitespace
        assertFalse("single non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with non‑whitespace surrounded by spaces should not be empty", StringUtilities.isEmpty(" a "));
        assertFalse("StringBuilder with text should not be empty", StringUtilities.isEmpty(new StringBuilder("text")));
        assertFalse("StringBuilder with mixed whitespace and text should not be empty", StringUtilities.isEmpty(new StringBuilder("  x  ")));
    }
}
