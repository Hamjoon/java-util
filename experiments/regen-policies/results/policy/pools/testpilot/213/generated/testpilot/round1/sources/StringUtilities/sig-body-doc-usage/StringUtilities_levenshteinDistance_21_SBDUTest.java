package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBDUTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases: both null
        assertEquals("Both null should be distance 0", 0,
                StringUtilities.levenshteinDistance(null, null));

        // One side null, other non‑null
        assertEquals("Null vs non‑null should be length of non‑null", 3,
                StringUtilities.levenshteinDistance(null, "abc"));
        assertEquals("Non‑null vs null should be length of non‑null", 3,
                StringUtilities.levenshteinDistance("abc", null));

        // Empty strings
        assertEquals("Empty vs empty should be 0", 0,
                StringUtilities.levenshteinDistance("", ""));
        assertEquals("Empty vs non‑empty should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("", "test"));
        assertEquals("Non‑empty vs empty should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("test", ""));

        // Identical strings
        assertEquals("Identical strings should have distance 0", 0,
                StringUtilities.levenshteinDistance("same", "same"));

        // Classic example from documentation
        assertEquals("kitten vs sitting should be 3", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Case‑sensitivity check
        assertEquals("Case‑sensitive difference should be 3", 3,
                StringUtilities.levenshteinDistance("ABC", "abc"));

        // Transposition does NOT count as a single edit (Levenshtein, not Damerau)
        assertEquals("Transposition should count as 2 edits", 2,
                StringUtilities.levenshteinDistance("ab", "ba"));

        // Using a CharSequence implementation other than String
        CharSequence cs1 = new StringBuilder("flaw");
        CharSequence cs2 = new StringBuilder("lawn");
        assertEquals("flaw vs lawn should be 2", 2,
                StringUtilities.levenshteinDistance(cs1, cs2));

        // Unicode characters
        assertEquals("Unicode characters distance", 1,
                StringUtilities.levenshteinDistance("café", "cafe"));
    }
}
