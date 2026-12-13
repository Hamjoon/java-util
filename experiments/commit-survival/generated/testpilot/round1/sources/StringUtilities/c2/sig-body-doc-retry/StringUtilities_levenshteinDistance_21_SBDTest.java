package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBDTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(3, StringUtilities.levenshteinDistance(null, "abc"));
        assertEquals(3, StringUtilities.levenshteinDistance("abc", null));
        assertEquals(4, StringUtilities.levenshteinDistance("", "test"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", ""));

        // Identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("identical", "identical"));
        assertEquals(0, StringUtilities.levenshteinDistance(new StringBuilder("builder"), new StringBuilder("builder")));

        // Simple insertions / deletions
        assertEquals(1, StringUtilities.levenshteinDistance("cat", "cats"));   // insertion
        assertEquals(1, StringUtilities.levenshteinDistance("cats", "cat"));   // deletion

        // Substitutions
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn")); // two substitutions
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting")); // classic example

        // Mixed operations
        assertEquals(3, StringUtilities.levenshteinDistance("Saturday", "Sunday"));
        assertEquals(2, StringUtilities.levenshteinDistance("gumbo", "gambol")); // insert + substitution

        // Unicode characters
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
        assertEquals(1, StringUtilities.levenshteinDistance("naïve", "naive"));
    }
}
