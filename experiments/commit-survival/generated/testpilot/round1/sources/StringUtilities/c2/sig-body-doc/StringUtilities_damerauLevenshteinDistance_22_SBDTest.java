package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class StringUtilities_damerauLevenshteinDistance_22_SBDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null / empty handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));

        // Identical strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("kitten", "kitten"));

        // Classic Levenshtein example (no transpositions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Simple transposition (should count as 1)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tset"));

        // Insertion / deletion
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("ab", "abcde"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("flaw", "lawn"));

        // Substitution only
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("abcd", "abef"));

        // Combination of operations including a transposition
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("abcdef", "abcfed"));

        // Hamcrest style assertion as an additional check
        assertThat(StringUtilities.damerauLevenshteinDistance("example", "samples"), Matchers.is(3));
    }
}
