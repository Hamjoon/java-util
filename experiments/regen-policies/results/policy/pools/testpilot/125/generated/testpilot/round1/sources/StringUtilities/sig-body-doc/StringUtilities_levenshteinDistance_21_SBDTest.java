package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_levenshteinDistance_21_SBDTest {

    @Test
    public void testLevenshteinDistance() {
        // degenerate cases
        assertEquals("Both null should be distance 0", 0, StringUtilities.levenshteinDistance(null, null));
        assertEquals("Null vs empty should be distance 0", 0, StringUtilities.levenshteinDistance(null, ""));
        assertEquals("Empty vs null should be distance 0", 0, StringUtilities.levenshteinDistance("", null));
        assertEquals("Null vs non‑empty should be length of non‑empty", 5,
                StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals("Non‑empty vs null should be length of non‑empty", 4,
                StringUtilities.levenshteinDistance("test", null));
        assertEquals("Empty vs non‑empty should be length of non‑empty", 3,
                StringUtilities.levenshteinDistance("", "abc"));
        assertEquals("Non‑empty vs empty should be length of non‑empty", 2,
                StringUtilities.levenshteinDistance("ab", ""));

        // identical strings
        assertEquals("Identical strings should have distance 0", 0,
                StringUtilities.levenshteinDistance("same", "same"));
        assertEquals("Identical CharSequence implementations should have distance 0", 0,
                StringUtilities.levenshteinDistance(new StringBuilder("builder"), new StringBuilder("builder")));

        // known distances
        assertEquals("kitten → sitting distance", 3,
                StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals("flaw → lawn distance", 2,
                StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals("intention → execution distance", 5,
                StringUtilities.levenshteinDistance("intention", "execution"));

        // case sensitivity
        assertEquals("Case difference should count as substitution", 1,
                StringUtilities.levenshteinDistance("Case", "case"));

        // Unicode handling (accented character)
        assertEquals("Accent difference should count as substitution", 1,
                StringUtilities.levenshteinDistance("café", "cafe"));

        // Longer strings with mixed operations
        String s1 = "The quick brown fox jumps over the lazy dog";
        String s2 = "The quick brown fox jumped over a lazy dog";
        assertEquals("Mixed insert/delete/substitution distance", 5,
                StringUtilities.levenshteinDistance(s1, s2));
    }
}
