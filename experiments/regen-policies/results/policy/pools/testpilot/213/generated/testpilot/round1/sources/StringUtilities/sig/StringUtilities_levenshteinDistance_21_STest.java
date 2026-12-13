package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_STest {

    @Test
    public void testLevenshteinDistance() {
        // identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));

        // classic examples
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));

        // empty vs non‑empty
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", ""));

        // case sensitivity
        assertEquals(1, StringUtilities.levenshteinDistance("Hello", "hello"));

        // Unicode handling
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));

        // null arguments should throw NullPointerException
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
