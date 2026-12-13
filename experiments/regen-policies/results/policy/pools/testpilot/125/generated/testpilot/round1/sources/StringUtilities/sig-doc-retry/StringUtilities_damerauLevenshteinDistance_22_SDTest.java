package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // Simple insertion – one extra character
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tests"));

        // Simple deletion – one missing character
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("tests", "test"));

        // Substitution – one character differs (distance should be 1)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tent"));

        // Transposition (swap) – should count as a single edit
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));

        // More complex case mixing insertions, deletions and transpositions
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));

        // Empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
    }
}
