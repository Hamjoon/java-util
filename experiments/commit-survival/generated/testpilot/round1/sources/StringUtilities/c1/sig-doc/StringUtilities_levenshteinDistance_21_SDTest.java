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

        // Null argument should result in NPE (as per typical contract)
        try {
            StringUtilities.levenshteinDistance(null, "test");
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }

        try {
            StringUtilities.levenshteinDistance("test", null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
