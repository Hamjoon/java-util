package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_8_SBTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty (defensive handling)
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings that contain only whitespace characters
        assertTrue("spaces only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tabs and newlines only should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Strings that contain non‑whitespace characters must not be empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
        assertFalse("string with mixed content should not be empty", StringUtilities.isEmpty(" abc "));
    }
}
