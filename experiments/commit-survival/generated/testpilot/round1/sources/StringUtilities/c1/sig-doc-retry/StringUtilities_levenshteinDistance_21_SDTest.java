package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SDTest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.levenshteinDistance("kitten", "kitten"));

        // Simple insertion – one extra character
        assertEquals(1, StringUtilities.levenshteinDistance("kitten", "kittens"));

        // Simple deletion – two characters removed
        assertEquals(2, StringUtilities.levenshteinDistance("kitten", "kitt"));

        // Substitution and mixed edits – classic example
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Empty vs non‑empty strings
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));

        // Unicode handling – accent difference counts as one edit
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // Null handling – the implementation treats null as an empty string
        // distance(null, "test") == length of "test"
        assertEquals(4, StringUtilities.levenshteinDistance(null, "test"));
        // distance("test", null) == length of "test"
        assertEquals(4, StringUtilities.levenshteinDistance("test", null));
        // distance(null, null) == 0
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
    }
}
