package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));

        // Empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("", "a"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ab", ""));

        // Identical strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("identical", "identical"));

        // Simple substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tent")); // e -> n

        // Simple insertion / deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tests")); // insertion at end
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "est"));   // deletion of leading 't'

        // Transposition cases (should be distance 1)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tset")); // swap 'e' and 's'
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("converse", "convesre")); // swap 'r' and 's'

        // More complex case (combination of operations)
        // "example" -> "samples"
        // Expected Damerau-Levenshtein distance is 3 (e->s, x->a, insert 's')
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }
}
