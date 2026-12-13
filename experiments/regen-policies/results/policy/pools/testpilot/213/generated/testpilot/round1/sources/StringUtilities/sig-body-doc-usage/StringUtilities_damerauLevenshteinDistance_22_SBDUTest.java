package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBDUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null / empty handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "cat"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("cat", ""));

        // Simple transposition – should count as 1 operation
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd")); // swap b and c

        // No transposition needed – same as classic Levenshtein
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // example from Javadoc

        // Mixed operations (substitution + transposition)
        // "example" -> "exampel" (swap l and e at the end) = 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("example", "exampel"));

        // Longer strings with multiple transpositions
        // "converse" -> "conserve" (swap r and s) = 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("converse", "conserve"));
    }
}
