package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SDTest {

    @Test
    public void testLevenshteinDistance() {
        // Identical strings should have distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("kitten", "kitten"));

        // Both strings empty
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));

        // One string empty
        assertEquals(5, StringUtilities.levenshteinDistance("hello", ""));
        assertEquals(5, StringUtilities.levenshteinDistance("", "world"));

        // Classic examples
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));

        // Case‑sensitivity check
        assertEquals(1, StringUtilities.levenshteinDistance("Case", "case"));

        // Unicode handling
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // Null arguments should throw NullPointerException (as per typical contract)
        try {
            StringUtilities.levenshteinDistance(null, "test");
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException ignored) {
        }

        try {
            StringUtilities.levenshteinDistance("test", null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException ignored) {
        }
    }
}
