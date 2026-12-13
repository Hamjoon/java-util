package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBDTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases: both null
        assertEquals("Both null should be distance 0", 0,
                StringUtilities.levenshteinDistance(null, null));

        // One null, one empty
        assertEquals("Null vs empty should be distance 0", 0,
                StringUtilities.levenshteinDistance(null, ""));
        assertEquals("Empty vs null should be distance 0", 0,
                StringUtilities.levenshteinDistance("", null));

        // One null, one non‑empty
        assertEquals("Null vs non‑empty should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals("Non‑empty vs null should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance("world", null));

        // Both empty
        assertEquals("Both empty should be distance 0", 0,
                StringUtilities.levenshteinDistance("", ""));

        // One empty, one non‑empty
        assertEquals("Empty vs non‑empty should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("", "test"));
        assertEquals("Non‑empty vs empty should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("test", ""));

        // Identical strings
        assertEquals("Identical strings should have distance 0", 0,
                StringUtilities.levenshteinDistance("identical", "identical"));

        // Classic examples
        assertEquals("kitten vs sitting distance", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals("flaw vs lawn distance", 2,
                StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Symmetry check
        assertEquals("Symmetry: s vs t == t vs s", 
                StringUtilities.levenshteinDistance("gumbo", "gambol"),
                StringUtilities.levenshteinDistance("gambol", "gumbo"));

        // Unicode handling (accented character)
        assertEquals("café vs cafe distance", 1,
                StringUtilities.levenshteinDistance("café", "cafe"));
    }
}
