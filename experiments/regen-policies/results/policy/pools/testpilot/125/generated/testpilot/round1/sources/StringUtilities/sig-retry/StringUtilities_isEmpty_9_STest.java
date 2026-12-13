package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // whitespace‑only strings are considered empty by the current implementation
        assertTrue("space should be empty", StringUtilities.isEmpty(" "));
        assertTrue("newline should be empty", StringUtilities.isEmpty("\n"));

        // non‑empty string should not be empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
