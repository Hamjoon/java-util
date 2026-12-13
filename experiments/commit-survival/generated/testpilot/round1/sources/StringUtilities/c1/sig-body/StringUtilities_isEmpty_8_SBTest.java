package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty (delegates to isWhitespace which treats null as true)
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty CharSequence
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));
        assertTrue("empty StringBuilder should be empty", StringUtilities.isEmpty(new StringBuilder()));

        // Whitespace only
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only should be empty", StringUtilities.isEmpty("\t\n\r"));
        assertTrue("StringBuilder with whitespace only should be empty",
                StringUtilities.isEmpty(new StringBuilder(" \t ")));

        // Non‑whitespace characters
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with mixed whitespace and non‑whitespace should not be empty",
                StringUtilities.isEmpty(" a "));
        assertFalse("StringBuilder with non‑whitespace should not be empty",
                StringUtilities.isEmpty(new StringBuilder("x")));

        // Verify that the method does not modify the input CharSequence
        StringBuilder sb = new StringBuilder("   ");
        StringUtilities.isEmpty(sb);
        assertEquals("Input CharSequence must remain unchanged", "   ", sb.toString());
    }
}
