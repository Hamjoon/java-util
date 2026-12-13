package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Both null → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));

        // One null, one non‑null → distance equals length of the non‑null string
        assertEquals(4, StringUtilities.damerauLevenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));

        // Empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", ""));

        // Classic Levenshtein example – no transpositions involved
        // "kitten" → "sitting" requires 3 edits (k→s, e→i, insert g)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Simple transposition should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd")); // swap b and c

        // A case where a transposition is not enough – two edits required
        // "abc" → "cba": swap a↔c (1) and then replace b↔b (no cost) → actually needs 2 edits
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("abc", "cba"));
    }
}
