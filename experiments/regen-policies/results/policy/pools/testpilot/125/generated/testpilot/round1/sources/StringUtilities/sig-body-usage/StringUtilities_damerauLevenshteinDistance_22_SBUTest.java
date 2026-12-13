package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null / empty handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));

        // Basic Levenshtein cases (no transpositions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("flaw", "lawn"));

        // Simple transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // Example from the source comment
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));

        // Longer strings with a single transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("converse", "convesre"));

        // Symmetry check
        int d1 = StringUtilities.damerauLevenshteinDistance("abcde", "abced");
        int d2 = StringUtilities.damerauLevenshteinDistance("abced", "abcde");
        assertEquals(d1, d2);
    }
}
