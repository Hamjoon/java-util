package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null and empty handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance(null, "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", null));

        // Simple insertion / deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("cat", "cats"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("cats", "cat"));

        // Substitution only
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Transposition (swap of adjacent characters)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));

        // Identical strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("same", "same"));
    }
}
