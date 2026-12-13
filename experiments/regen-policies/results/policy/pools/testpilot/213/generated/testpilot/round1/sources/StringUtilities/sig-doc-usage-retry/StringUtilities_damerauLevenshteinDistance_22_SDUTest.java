package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("same", "same"));

        // basic insert/delete/replace (same as classic Levenshtein)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting")); // k→s, e→i, insert g

        // transposition should be counted as a single operation
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back")); // "oo"→"a", "k"↔"c" (transposition + replace)

        // mixed operations
        // The correct Damerau‑Levenshtein distance between "example" and "samples" is 3:
        // 1) replace leading 'e' with 's'
        // 2) delete the 'x'
        // 3) insert a trailing 's'
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));

        // one empty string
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("world", ""));
    }
}
