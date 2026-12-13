package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters should be considered empty
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only should be empty", StringUtilities.isEmpty("\t\n"));
        assertTrue("Unicode whitespace should be empty", StringUtilities.isEmpty("\u2003\u2009")); // em space & thin space

        // Strings containing any non‑whitespace character should NOT be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading/trailing whitespace but a character inside should not be empty",
                StringUtilities.isEmpty("  x  "));
        assertFalse("string with mixed whitespace and characters should not be empty",
                StringUtilities.isEmpty("\nHello World\t"));
    }
}
