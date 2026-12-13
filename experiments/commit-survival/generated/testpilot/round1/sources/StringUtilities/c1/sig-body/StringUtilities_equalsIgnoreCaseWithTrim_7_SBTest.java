package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null should be considered equal
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null and one non‑null should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "test"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("test", null));

        // Equality ignoring case and surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  HelloWorld  ", "helloworld"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tFooBar\n", "  foobar  "));

        // Inequality cases
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  abc", "abcd"));

        // Internal whitespace is not trimmed, so should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("a b c", "abc"));

        // Empty string vs whitespace-only string should be true after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", "   "));

        // Mixed case with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  MiXeD CaSe  ", "mixed case"));
    }
}
