package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // empty source → distance = length of target (all insertions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));
        // empty target → distance = length of source (all deletions)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));

        // classic Levenshtein example (no transpositions)
        // "kitten" → "sitting" requires 3 edits (k→s, e→i, insert g)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // transposition should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance(new StringBuilder("ab"), new StringBuilder("ba")));

        // combination of operations
        // "example" → "samples": 3 edits (e→s, x→a, insert s)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }
}
