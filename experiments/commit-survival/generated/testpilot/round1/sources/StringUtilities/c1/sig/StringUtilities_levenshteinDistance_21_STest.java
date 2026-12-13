package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StringUtilities_levenshteinDistance_21_STest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings should have distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("kitten", "kitten"));

        // Empty vs non‑empty strings
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("world", ""));

        // Known Levenshtein distances from classic examples
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Case sensitivity (different case counts as a substitution)
        assertEquals(1, StringUtilities.levenshteinDistance("Case", "case"));

        // Unicode characters
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // Single character change
        assertEquals(1, StringUtilities.levenshteinDistance("a", "b"));

        // Both strings empty
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
    }
}
