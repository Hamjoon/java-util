package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SUTest {

    @Test
    public void testLevenshteinDistance() {
        // Both strings empty → distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));

        // One string empty → distance equals length of the other string
        assertEquals(5, StringUtilities.levenshteinDistance("hello", ""));
        assertEquals(5, StringUtilities.levenshteinDistance("", "world"));

        // Classic example from Wikipedia: "kitten" → "sitting" distance 3
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));

        // Additional known cases
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals(1, StringUtilities.levenshteinDistance("Test", "test"));
    }
}
