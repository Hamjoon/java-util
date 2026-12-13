package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SUTest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings should have distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("abc", "abc"));

        // Empty string vs non‑empty string
        assertEquals(3, StringUtilities.levenshteinDistance("", "abc"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", ""));

        // Classic example from Wikipedia
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Another well‑known pair
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Unicode handling (accented character)
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // Simple transposition (Levenshtein counts it as two edits)
        assertEquals(2, StringUtilities.levenshteinDistance("ab", "ba"));
    }
}
