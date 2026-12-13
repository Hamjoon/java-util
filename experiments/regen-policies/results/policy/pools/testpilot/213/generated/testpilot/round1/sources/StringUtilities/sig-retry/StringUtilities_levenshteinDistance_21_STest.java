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

        // null arguments – the implementation treats null as an empty string,
        // so the distance equals the length of the non‑null argument.
        assertEquals(4, StringUtilities.levenshteinDistance(null, "test"));
        assertEquals(4, StringUtilities.levenshteinDistance("test", null));
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
    }
}
