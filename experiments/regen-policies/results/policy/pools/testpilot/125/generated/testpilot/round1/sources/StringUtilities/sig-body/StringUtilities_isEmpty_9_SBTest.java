package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string
        assertTrue(StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters
        assertTrue(StringUtilities.isEmpty("   "));
        assertTrue(StringUtilities.isEmpty("\t\n\r"));

        // Strings containing non‑whitespace characters should not be empty
        assertFalse(StringUtilities.isEmpty("a"));
        assertFalse(StringUtilities.isEmpty(" a "));
        assertFalse(StringUtilities.isEmpty("text"));
    }
}
