package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Identical strings – distance should be 0
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("test", "test"));

        // Simple substitution
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tent"));

        // Insertion at the end
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tests"));

        // Deletion (remove a character)
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tst"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("test", "tes"));

        // Transposition (swap of adjacent characters) counts as 1
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ab", "ba"));
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));

        // Empty strings
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("abc", ""));
    }
}
