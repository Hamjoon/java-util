package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_STest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings → distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("kitten", "kitten"));

        // Classic example: kitten → sitting
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Empty vs non‑empty strings
        assertEquals(2, StringUtilities.levenshteinDistance("", "ab"));
        assertEquals(2, StringUtilities.levenshteinDistance("ab", ""));
        assertEquals(1, StringUtilities.levenshteinDistance("a", ""));
        assertEquals(1, StringUtilities.levenshteinDistance("", "a"));

        // Simple substitution/insertion/deletion
        // The correct Levenshtein distance between "flaw" and "lawn" is 2
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Unicode handling (accented character)
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // Null arguments should result in NPE (as per typical contract)
        try {
            StringUtilities.levenshteinDistance(null, "test");
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException ignored) {
        }

        try {
            StringUtilities.levenshteinDistance("test", null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException ignored) {
        }
    }
}
