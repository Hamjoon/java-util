package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBDTest {

    @Test
    public void testRegionMatches() {
        // Simple case‑sensitive match
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0,
                "Hello", 0, 5));

        // Case‑sensitive mismatch because of case difference
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 0,
                "hello", 0, 5));

        // Case‑insensitive match succeeds
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0,
                "hello", 0, 5));

        // Region longer than source – should be false
        assertFalse(StringUtilities.regionMatches("abc", false, 1,
                "abcd", 0, 3));

        // Negative start index – should be false
        assertFalse(StringUtilities.regionMatches("abc", false, -1,
                "abc", 0, 2));

        // Negative length – should be false
        assertFalse(StringUtilities.regionMatches("abc", false, 0,
                "abc", 0, -1));

        // Using non‑String CharSequence (StringBuilder) – match
        CharSequence cs = new StringBuilder("abcdef");
        CharSequence sub = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs, false, 2,
                sub, 0, 3));

        // Using non‑String CharSequence with ignoreCase – match
        CharSequence cs2 = new StringBuilder("AbCDeF");
        CharSequence sub2 = new StringBuilder("cde");
        assertTrue(StringUtilities.regionMatches(cs2, true, 2,
                sub2, 0, 3));

        // Mismatch in characters – should be false
        assertFalse(StringUtilities.regionMatches("abcdef", false, 1,
                "abz", 0, 3));

        // Zero length region – always true
        assertTrue(StringUtilities.regionMatches("any", false, 2,
                "any", 1, 0));
    }
}
