package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_STest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null → true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null, one non‑null → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Simple case‑insensitive match with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HelloWorld  ", "helloworld"));

        // Different content → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));

        // Internal whitespace is not trimmed → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello World", "helloworld"));

        // Empty strings and whitespace‑only strings are considered equal after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\t\n", ""));

        // Case‑insensitive match
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("TeSt", "test"));

        // Whitespace only on one side
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  test", "test  "));

        // Different lengths after trim → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test ", "test  a"));
    }
}
