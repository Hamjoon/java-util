package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBDUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Both null – should be zero distance
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));

        // One side null – distance equals length of the other side
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", null));

        // Empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("hi", ""));

        // Simple transposition – should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // Example from the Javadoc comment
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("book", "back"));

        // No transpositions needed – behaves like classic Levenshtein
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Mixed operations (insert, delete, replace, transposition)
        // "example" -> "samples"
        // Expected distance: 3 (e→s, x→a, transposition of 'm' and 'p')
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }
}
