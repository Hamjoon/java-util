package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings that contain only whitespace are treated as empty by StringUtilities.isEmpty
        assertTrue("single space should be empty", StringUtilities.isEmpty(" "));
        assertTrue("newline should be empty", StringUtilities.isEmpty("\n"));

        // Non‑empty strings (containing at least one non‑whitespace character) should not be empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
