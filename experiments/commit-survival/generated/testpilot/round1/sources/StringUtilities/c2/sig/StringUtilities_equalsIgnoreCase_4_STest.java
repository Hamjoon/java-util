package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCase_4_STest {

    @Test
    public void testEqualsIgnoreCase() {
        // Both null should be considered equal (null‑safe implementation)
        assertTrue(StringUtilities.equalsIgnoreCase(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCase(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCase("test", null));

        // Empty strings
        assertTrue(StringUtilities.equalsIgnoreCase("", ""));
        assertFalse(StringUtilities.equalsIgnoreCase("", " "));
        assertFalse(StringUtilities.equalsIgnoreCase(" ", ""));

        // Simple case‑insensitive matches
        assertTrue(StringUtilities.equalsIgnoreCase("hello", "HELLO"));
        assertTrue(StringUtilities.equalsIgnoreCase("HeLLo WoRLd", "hEllo wOrLD"));
        assertTrue(StringUtilities.equalsIgnoreCase("Java", "java"));

        // Mismatched strings
        assertFalse(StringUtilities.equalsIgnoreCase("hello", "world"));
        assertFalse(StringUtilities.equalsIgnoreCase("hello", "helloo"));
        assertFalse(StringUtilities.equalsIgnoreCase("hello!", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCase("hello", "hell0")); // zero vs o

        // Strings with whitespace differences
        assertFalse(StringUtilities.equalsIgnoreCase("hello ", "hello"));
        assertFalse(StringUtilities.equalsIgnoreCase(" hello", "hello"));
    }
}
