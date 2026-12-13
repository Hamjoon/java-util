package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBUTest {

    @Test
    public void testLevenshteinDistance() {
        // Basic known example from the documentation
        assertEquals("kitten vs sitting should be 3", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Identical strings have distance 0
        assertEquals("identical strings", 0,
                StringUtilities.levenshteinDistance("identical", "identical"));

        // Empty vs non‑empty strings
        assertEquals("empty vs non‑empty", 5,
                StringUtilities.levenshteinDistance("", "hello"));
        assertEquals("non‑empty vs empty", 4,
                StringUtilities.levenshteinDistance("test", ""));

        // Null handling – treated like empty strings
        assertEquals("null vs empty", 0,
                StringUtilities.levenshteinDistance(null, null));
        assertEquals("null vs non‑empty", 6,
                StringUtilities.levenshteinDistance(null, "string"));
        assertEquals("non‑empty vs null", 7,
                StringUtilities.levenshteinDistance("another", null));

        // Simple substitution case
        assertEquals("single substitution", 1,
                StringUtilities.levenshteinDistance("cat", "bat"));

        // Transposition is NOT a single edit in Levenshtein distance
        // "ab" -> "ba" requires two edits (delete+insert or two substitutions)
        assertEquals("transposition requires two edits", 2,
                StringUtilities.levenshteinDistance("ab", "ba"));
    }
}
