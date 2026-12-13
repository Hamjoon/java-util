package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty (depends on implementation, but typical behavior)
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters
        assertTrue("space only should be empty", StringUtilities.isEmpty(" "));
        assertTrue("tab only should be empty", StringUtilities.isEmpty("\t"));
        assertTrue("newline only should be empty", StringUtilities.isEmpty("\n"));
        assertTrue("mixed whitespace should be empty", StringUtilities.isEmpty(" \t\n\r"));

        // Strings with non‑whitespace characters should not be empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading whitespace should not be empty", StringUtilities.isEmpty(" a"));
        assertFalse("string with trailing whitespace should not be empty", StringUtilities.isEmpty("a "));
        assertFalse("string with internal whitespace should not be empty", StringUtilities.isEmpty("a b"));
        assertFalse("numeric string should not be empty", StringUtilities.isEmpty("123"));
    }
}
