package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SDUTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // A string containing only whitespace is considered empty by the current implementation
        assertTrue("whitespace string should be empty", StringUtilities.isEmpty(" "));

        // A non‑empty string should not be considered empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
