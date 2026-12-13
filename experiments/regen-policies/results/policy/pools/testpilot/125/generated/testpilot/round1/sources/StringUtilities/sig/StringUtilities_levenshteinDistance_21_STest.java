package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_STest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.levenshteinDistance("kitten", "kitten"));

        // Single insertion
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "kittens"));

        // Deletions
        assertEquals(2, StringUtilities.levenshteinDistance("kitten", "kitt"));

        // Multiple edits (substitutions + insertions)
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Empty source string
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));

        // Both strings empty
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));

        // Unicode handling – accent difference
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
    }
}
