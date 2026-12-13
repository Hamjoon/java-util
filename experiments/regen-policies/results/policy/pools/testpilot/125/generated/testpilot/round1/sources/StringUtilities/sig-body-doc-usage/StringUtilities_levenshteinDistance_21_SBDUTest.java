package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBDUTest {

    @Test
    public void testLevenshteinDistance() {
        // Typical example from the literature
        assertEquals("kitten vs sitting should be 3", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Another known pair
        assertEquals("flaw vs lawn should be 2", 2,
                StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Identical strings – distance 0
        assertEquals("identical strings should be 0", 0,
                StringUtilities.levenshteinDistance("identical", "identical"));

        // Empty vs non‑empty
        assertEquals("empty vs non‑empty should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance("", "hello"));
        assertEquals("non‑empty vs empty should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance("world", ""));

        // Both empty
        assertEquals("both empty should be 0", 0,
                StringUtilities.levenshteinDistance("", ""));

        // Null handling – both null
        assertEquals("both null should be 0", 0,
                StringUtilities.levenshteinDistance(null, null));

        // Null vs non‑null
        assertEquals("null vs non‑null should be length of non‑null", 4,
                StringUtilities.levenshteinDistance(null, "test"));
        assertEquals("non‑null vs null should be length of non‑null", 4,
                StringUtilities.levenshteinDistance("test", null));

        // Case sensitivity
        assertEquals("case‑different strings should count as substitutions", 1,
                StringUtilities.levenshteinDistance("Case", "case"));
    }
}
