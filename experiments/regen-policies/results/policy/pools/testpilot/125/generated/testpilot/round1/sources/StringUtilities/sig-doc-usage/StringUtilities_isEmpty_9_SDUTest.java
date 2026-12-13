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

        // String with only whitespace is NOT empty (method checks length, not trim)
        assertFalse("whitespace string should not be empty", StringUtilities.isEmpty("   "));

        // Non‑empty string should not be empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("hello"));
    }
}
