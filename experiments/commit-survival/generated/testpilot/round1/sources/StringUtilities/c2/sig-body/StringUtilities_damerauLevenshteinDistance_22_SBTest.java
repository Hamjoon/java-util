package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Both null → 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));

        // One null, other empty → 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, ""));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", null));

        // One null, other non‑empty → length of the non‑empty string
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("world", null));

        // Both empty → 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));

        // One empty, other non‑empty → length of the non‑empty string
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("xyz", ""));

        // Simple insertion / deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abc", "ab"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "abc"));

        // Simple substitution
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("flaw", "lawn")); // f→l, w→n

        // Classic Levenshtein example (no transpositions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Transposition should cost 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tset"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "abdc")); // swap c and d

        // Combination of operations
        // "example" → "samples": delete e, substitute x→s, transpose a↔m, insert s at end → total 4
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }
}
