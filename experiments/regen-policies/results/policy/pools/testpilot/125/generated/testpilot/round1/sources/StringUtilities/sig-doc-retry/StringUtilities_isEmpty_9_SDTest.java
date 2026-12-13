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

        // A string containing only whitespace is considered empty by StringUtilities
        assertTrue(StringUtilities.isEmpty(" "));

        // A non‑empty string should not be considered empty
        assertFalse(StringUtilities.isEmpty("abc"));
    }
}
