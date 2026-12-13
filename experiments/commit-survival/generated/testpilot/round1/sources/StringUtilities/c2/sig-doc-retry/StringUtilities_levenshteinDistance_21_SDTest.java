package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SDTest {

    @Test
    public void testLevenshteinDistance() {
        // identical strings → distance 0
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));

        // one empty, one non‑empty → distance equals length of the non‑empty string
        assertEquals(5, StringUtilities.levenshteinDistance("abcde", ""));
        assertEquals(5, StringUtilities.levenshteinDistance("", "abcde"));

        // simple insertion / deletion
        assertEquals(1, StringUtilities.levenshteinDistance("test", "tent")); // substitution
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn")); // two edits
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting")); // classic example

        // using other CharSequence implementations (StringBuilder)
        // Only one character differs (d → f), so distance is 1
        assertEquals(1, StringUtilities.levenshteinDistance(new StringBuilder("abcd"), new StringBuilder("abcf")));
    }
}
