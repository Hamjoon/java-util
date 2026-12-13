package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // Empty source – distance equals length of target (all insertions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));

        // Empty target – distance equals length of source (all deletions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));

        // Classic Levenshtein example – Damerau distance should be the same here (no transpositions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Simple transposition – should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // Transposition inside a longer string
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));

        // Verify that the method works with any CharSequence implementation (e.g., StringBuilder)
        CharSequence src = new StringBuilder("converse");
        CharSequence tgt = new StringBuilder("conserve");
        // "converse" → "conserve" requires two edits because the transposition is not adjacent
        assertEquals(2, StringUtilities.damerauLevenshteinDistance(src, tgt));
    }
}
