package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_STest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both arguments null → true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One argument null → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Simple case‑insensitive match with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HelloWorld  ", "helloworld"));

        // Different strings → false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));

        // Internal whitespace is not trimmed, so strings differ
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello World", "helloworld"));

        // Empty string vs. string that becomes empty after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", ""));

        // Various whitespace characters (tab, newline) are trimmed
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tFoo\n", "foo"));
    }
}
