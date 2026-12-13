package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_STest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("kitten", "kitten"));

        // single insertion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "kittens"));

        // single deletion
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "kitt"));

        // single substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("kitten", "sitten"));

        // single transposition (the implementation treats transposition as two edits)
        assertEquals(2, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // combination of operations
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("example", "samples"));

        // empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("", "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", ""));

        // Unicode characters
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("café", "cafe"));
    }
}
