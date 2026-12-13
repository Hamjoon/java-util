package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases
        assertEquals("Both null should be distance 0", 0, StringUtilities.levenshteinDistance(null, null));
        assertEquals("Null vs empty should be distance 0", 0, StringUtilities.levenshteinDistance(null, ""));
        assertEquals("Empty vs null should be distance 0", 0, StringUtilities.levenshteinDistance("", null));
        assertEquals("Empty vs empty should be distance 0", 0, StringUtilities.levenshteinDistance("", ""));
        assertEquals("Null vs non‑empty should be length of non‑empty", 5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals("Non‑empty vs null should be length of non‑empty", 5, StringUtilities.levenshteinDistance("world", null));
        assertEquals("Empty vs non‑empty should be length of non‑empty", 4, StringUtilities.levenshteinDistance("", "test"));
        assertEquals("Non‑empty vs empty should be length of non‑empty", 6, StringUtilities.levenshteinDistance("sample", ""));

        // Identical strings
        assertEquals("Identical strings should have distance 0", 0, StringUtilities.levenshteinDistance("same", "same"));
        assertEquals("Identical Unicode strings should have distance 0", 0, StringUtilities.levenshteinDistance("café", "café"));

        // Simple transformations
        assertEquals("One substitution", 1, StringUtilities.levenshteinDistance("cat", "bat"));
        assertEquals("One insertion", 1, StringUtilities.levenshteinDistance("cat", "cats"));
        assertEquals("One deletion", 1, StringUtilities.levenshteinDistance("cats", "cat"));

        // Classic example
        assertEquals("kitten vs sitting should be 3", 3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Case sensitivity
        assertEquals("Case difference should count as substitution", 1, StringUtilities.levenshteinDistance("Case", "case"));

        // Unicode handling (different code points)
        assertEquals("Unicode substitution", 1, StringUtilities.levenshteinDistance("naïve", "naive"));
        assertEquals("Unicode insertion", 2, StringUtilities.levenshteinDistance("résumé", "resume"));
    }
}
