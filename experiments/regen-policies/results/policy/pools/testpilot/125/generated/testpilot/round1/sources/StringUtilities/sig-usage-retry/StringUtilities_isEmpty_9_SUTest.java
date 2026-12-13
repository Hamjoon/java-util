package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // strings containing only whitespace are considered empty by StringUtilities.isEmpty
        assertTrue("space string should be empty", StringUtilities.isEmpty(" "));
        assertTrue("newline string should be empty", StringUtilities.isEmpty("\n"));

        // strings containing any non‑whitespace character are not empty
        assertFalse("single character should not be empty", StringUtilities.isEmpty("a"));
        assertFalse("multiple characters should not be empty", StringUtilities.isEmpty("test"));
        assertFalse("unicode character should not be empty", StringUtilities.isEmpty("\u2603"));
    }
}
