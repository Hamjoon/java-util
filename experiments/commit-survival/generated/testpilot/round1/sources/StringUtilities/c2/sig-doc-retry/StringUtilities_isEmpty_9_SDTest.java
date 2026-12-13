package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue(StringUtilities.isEmpty(null));

        // Empty string should be considered empty
        assertTrue(StringUtilities.isEmpty(""));

        // Strings containing only whitespace are considered empty by this implementation
        assertTrue(StringUtilities.isEmpty(" "));
        assertTrue(StringUtilities.isEmpty("\n"));

        // Strings containing any non‑whitespace character are not empty
        assertFalse(StringUtilities.isEmpty("test"));
        assertFalse(StringUtilities.isEmpty("  leading and trailing  "));
    }
}
