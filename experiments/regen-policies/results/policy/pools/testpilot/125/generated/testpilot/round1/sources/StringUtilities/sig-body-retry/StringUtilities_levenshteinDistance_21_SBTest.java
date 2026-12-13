package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(0, StringUtilities.levenshteinDistance(null, ""));
        assertEquals(0, StringUtilities.levenshteinDistance("", null));
        assertEquals(3, StringUtilities.levenshteinDistance(null, "abc"));
        assertEquals(3, StringUtilities.levenshteinDistance("abc", null));
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", ""));

        // Identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));
        assertEquals(0, StringUtilities.levenshteinDistance("12345", "12345"));

        // Known distances
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting")); // classic example
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals(1, StringUtilities.levenshteinDistance("book", "books"));
        assertEquals(1, StringUtilities.levenshteinDistance("books", "book"));

        // Case‑sensitivity
        assertEquals(1, StringUtilities.levenshteinDistance("Case", "case"));

        // Unicode handling
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
        // The distance between "naïve" and "naive" is 1 (replace 'ï' with 'i')
        assertEquals(1, StringUtilities.levenshteinDistance("naïve", "naive"));
    }
}
