package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null handling
        assertEquals("Both null should be distance 0", 0,
                StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals("Null source, non‑null target", 3,
                StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals("Non‑null source, null target", 2,
                StringUtilities.damerauLevenshteinDistance("ab", null));

        // Empty strings
        assertEquals("Both empty strings", 0,
                StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals("Empty source, non‑empty target", 4,
                StringUtilities.damerauLevenshteinDistance("", "test"));
        assertEquals("Non‑empty source, empty target", 5,
                StringUtilities.damerauLevenshteinDistance("hello", ""));

        // Simple insert/delete/substitution
        assertEquals("Insertion", 1,
                StringUtilities.damerauLevenshteinDistance("cat", "cats"));
        assertEquals("Deletion", 1,
                StringUtilities.damerauLevenshteinDistance("cats", "cat"));
        assertEquals("Substitution", 1,
                StringUtilities.damerauLevenshteinDistance("cat", "cut"));

        // Classic Levenshtein example (no transpositions needed)
        assertEquals("kitten → sitting", 3,
                StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Transposition cases – should cost 1
        assertEquals("Simple transposition", 1,
                StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals("Transposition in middle of string", 1,
                StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));
        assertEquals("Transposition with surrounding matches", 1,
                StringUtilities.damerauLevenshteinDistance("test", "tset"));

        // Ensure transposition is not incorrectly applied when characters are not adjacent
        assertEquals("Non‑adjacent swap requires two edits", 2,
                StringUtilities.damerauLevenshteinDistance("abcd", "badc"));
    }
}
