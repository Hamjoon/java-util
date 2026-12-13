package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters should be considered empty
        assertTrue("space-only string should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline string should be empty", StringUtilities.isEmpty("\t\n"));

        // Non‑empty strings should not be considered empty
        assertFalse("single non‑whitespace character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with surrounding whitespace but containing a character should not be empty",
                StringUtilities.isEmpty(" a "));
    }
}
