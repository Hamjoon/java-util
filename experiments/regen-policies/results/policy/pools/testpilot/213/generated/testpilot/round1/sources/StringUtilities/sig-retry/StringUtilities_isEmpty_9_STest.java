package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

// com.cedarsoftware.util.StringUtilities
// public static boolean isEmpty(String s)
public class StringUtilities_isEmpty_9_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null string should be empty", StringUtilities.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", StringUtilities.isEmpty(""));

        // whitespace is considered empty by the implementation
        assertTrue("string with a space should be considered empty", StringUtilities.isEmpty(" "));

        // typical non‑empty string
        assertFalse("non‑empty string should not be empty", StringUtilities.isEmpty("abc"));

        // the literal text "null" is not empty
        assertFalse("string \"null\" should not be empty", StringUtilities.isEmpty("null"));
    }
}
