package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SBDUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Strings containing only whitespace characters should be considered empty
        assertTrue("space only should be empty", StringUtilities.isEmpty("   "));
        assertTrue("tab and newline only should be empty", StringUtilities.isEmpty("\t\n\r"));

        // Non‑empty strings should not be considered empty
        assertFalse("single character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("string with leading/trailing whitespace but content should not be empty", StringUtilities.isEmpty(" a "));
        assertFalse("numeric string should not be empty", StringUtilities.isEmpty("123"));
    }
}
