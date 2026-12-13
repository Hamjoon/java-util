package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("same", "same"));

        // classic Levenshtein example (no transpositions needed)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // transposition should be counted as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // b o o k → b a c k (replace o→a, o→c)

        // mixed operations (insert, delete, replace, transposition)
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ca", "abc")); // c a → a b c (insert b, transposition a↔c)

        // one empty string
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("world", ""));
    }
}
