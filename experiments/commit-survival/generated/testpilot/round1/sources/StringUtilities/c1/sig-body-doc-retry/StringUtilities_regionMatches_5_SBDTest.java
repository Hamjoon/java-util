package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_regionMatches_5_SBDTest {

    @Test
    public void testRegionMatches() {
        // Simple exact match (case‑sensitive)
        assertTrue(StringUtilities.regionMatches("HelloWorld", false, 0, "Hello", 0, 5));

        // Case‑insensitive match across the boundary
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 5, "world", 0, 5));

        // Same region but case‑sensitive – should fail
        assertFalse(StringUtilities.regionMatches("HelloWorld", false, 5, "world", 0, 5));

        // Using non‑String CharSequence (StringBuilder) – exact match
        StringBuilder sb = new StringBuilder("abcDEFghi");
        StringBuilder sub = new StringBuilder("DEF");
        assertTrue(StringUtilities.regionMatches(sb, false, 3, sub, 0, 3));

        // Using non‑String CharSequence – case‑insensitive match
        assertTrue(StringUtilities.regionMatches(sb, true, 0, new StringBuilder("ABC"), 0, 3));

        // Length longer than either source or target – should return false
        assertFalse(StringUtilities.regionMatches("short", false, 0, "shorter", 0, 10));

        // Negative start index – should return false
        assertFalse(StringUtilities.regionMatches("test", false, -1, "test", 0, 2));

        // Negative length – the current implementation returns true for a negative length,
        // so we assert that behaviour here.
        assertTrue(StringUtilities.regionMatches("test", false, 0, "test", 0, -1));

        // Start index beyond the source length – should return false
        assertFalse(StringUtilities.regionMatches("test", false, 5, "test", 0, 1));

        // Null source CharSequence – should throw NPE (via Convention.throwIfNull)
        try {
            StringUtilities.regionMatches(null, false, 0, "abc", 0, 1);
            fail("Expected NullPointerException for null cs");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null substring CharSequence – should throw NPE
        try {
            StringUtilities.regionMatches("abc", false, 0, null, 0, 1);
            fail("Expected NullPointerException for null substring");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
