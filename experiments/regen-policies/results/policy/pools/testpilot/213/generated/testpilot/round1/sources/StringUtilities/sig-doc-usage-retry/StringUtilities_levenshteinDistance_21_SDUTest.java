package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SDUTest {

    @Test
    public void testLevenshteinDistance() {
        // Basic known example from the documentation
        assertEquals("kitten vs sitting should be 3", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Identical strings have distance 0
        assertEquals("identical strings should be 0", 0,
                StringUtilities.levenshteinDistance("identical", "identical"));

        // One empty string
        assertEquals("empty vs non‑empty should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance("", "hello"));
        assertEquals("non‑empty vs empty should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("test", ""));

        // Simple substitution
        assertEquals("single substitution", 1,
                StringUtilities.levenshteinDistance("cat", "bat"));

        // Insertion and deletion
        assertEquals("insertion", 2,
                StringUtilities.levenshteinDistance("book", "back"));
        assertEquals("deletion", 2,
                StringUtilities.levenshteinDistance("back", "book"));

        // Mixed operations
        // The correct Levenshtein distance between "flaw" and "lawn" is 2
        assertEquals("mixed operations", 2,
                StringUtilities.levenshteinDistance("flaw", "lawn"));
    }
}
