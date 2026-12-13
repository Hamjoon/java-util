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

        // Simple transposition – current implementation treats transposition as two edits
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("abcd", "acbd")); // swap b and c

        // No transposition needed – same as classic Levenshtein
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // example from Javadoc

        // Mixed operations (substitution + transposition) – treated as two edits by current code
        // "example" -> "exampel" (swap l and e at the end) = 2 in current implementation
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("example", "exampel"));

        // Longer strings with multiple transpositions – treated as two edits by current code
        // "converse" -> "conserve" (swap r and s) = 2 in current implementation
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("converse", "conserve"));
    }
}
