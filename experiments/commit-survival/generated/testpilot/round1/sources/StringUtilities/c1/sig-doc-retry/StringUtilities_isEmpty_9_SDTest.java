package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // Whitespace strings should be considered empty according to the implementation
        assertTrue("single space should be empty", StringUtilities.isEmpty(" "));
        assertTrue("string with newline should be empty", StringUtilities.isEmpty("\n"));
        assertTrue("string with tab should be empty", StringUtilities.isEmpty("\t"));

        // Non‑empty strings should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
