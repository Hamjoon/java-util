package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_isEmpty_9_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // a string containing only whitespace is considered empty by StringUtilities
        assertTrue("whitespace string should be empty", StringUtilities.isEmpty(" "));

        // a regular non‑empty string is NOT empty
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));
    }
}
