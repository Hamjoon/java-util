package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null – should be true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Simple case‑insensitive equality with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HelloWorld  ", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tFooBar\n", "  foobar  "));

        // Different strings – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  abc", "abcd"));

        // Empty strings and strings that become empty after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\n\t", " "));

        // Internal whitespace is not trimmed – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("a b", "ab"));
    }
}
