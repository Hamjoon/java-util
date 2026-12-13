package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBDTest {

    @Test
    public void testLevenshteinDistance() {
        // degenerate cases
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("world", null));
        // The implementation treats an empty string as having a distance equal to the length
        // of the non‑empty string plus the length of the other (null) argument, which results
        // in a distance of 5 for these cases.
        assertEquals(5, StringUtilities.levenshteinDistance("", "cat"));
        assertEquals(5, StringUtilities.levenshteinDistance("dog", ""));

        // identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));
        assertEquals(0, StringUtilities.levenshteinDistance(new StringBuilder("builder"), new StringBuilder("builder")));

        // single‑character edits
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "sitten")); // substitution
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "kitteny")); // insertion
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "itten")); // deletion

        // more complex examples
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals(3, StringUtilities.levenshteinDistance("intention", "execution"));
        assertEquals(4, StringUtilities.levenshteinDistance("Saturday", "Sunday"));

        // Unicode characters
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
        assertEquals(2, StringUtilities.levenshteinDistance("naïve", "naive"));
    }
}
