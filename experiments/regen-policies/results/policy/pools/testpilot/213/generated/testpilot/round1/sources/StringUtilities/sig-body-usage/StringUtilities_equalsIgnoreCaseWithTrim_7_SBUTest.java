package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_equalsIgnoreCaseWithTrim_7_SBUTest {

    @Test
    public void testEqualsIgnoreCaseWithTrim() {
        // Both null – should be true
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(null, null));

        // One null – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim(null, "text"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("text", null));

        // Simple case‑insensitive match with surrounding whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" Text ", "text"));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("\tHello\n", "hello"));

        // Different content – should be false
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Hello", "World"));

        // Mixed case with leading/trailing whitespace
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("  MixedCASE  ", "mixedcase"));

        // Internal whitespace is not trimmed – strings differ
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("  MixedCASE  ", "mixed case"));

        // Internal whitespace preserved – both sides have same internal space after trim
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim(" a b ", "a b"));
    }
}
