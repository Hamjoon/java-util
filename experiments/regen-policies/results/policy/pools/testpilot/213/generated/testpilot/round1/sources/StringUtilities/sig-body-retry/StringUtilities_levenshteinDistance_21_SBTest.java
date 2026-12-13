package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_levenshteinDistance_21_SBTest {

    @Test
    public void testLevenshteinDistance() {
        // Degenerate cases
        assertEquals(0, StringUtilities.levenshteinDistance(null, null));
        assertEquals(0, StringUtilities.levenshteinDistance("", ""));
        assertEquals(0, StringUtilities.levenshteinDistance(null, ""));
        assertEquals(0, StringUtilities.levenshteinDistance("", null));
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("hello", null));
        assertEquals(3, StringUtilities.levenshteinDistance("", "cat"));
        assertEquals(3, StringUtilities.levenshteinDistance("cat", ""));

        // Identical strings
        assertEquals(0, StringUtilities.levenshteinDistance("same", "same"));
        assertEquals(0, StringUtilities.levenshteinDistance("😀", "😀")); // Unicode single code point

        // Simple known distances
        assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
        assertEquals(2, StringUtilities.levenshteinDistance("flaw", "lawn"));
        assertEquals(1, StringUtilities.levenshteinDistance("test", "tent"));
        assertEquals(4, StringUtilities.levenshteinDistance("abcd", "wxyz"));

        // Cases with insertions and deletions only
        assertEquals(2, StringUtilities.levenshteinDistance("abc", "a"));
        assertEquals(2, StringUtilities.levenshteinDistance("a", "abc"));

        // Cases with Unicode characters (multi‑byte but single char)
        assertEquals(1, StringUtilities.levenshteinDistance("café", "cafe"));
        // The character 'ï' is a single code point, so the distance is 1 (substitution)
        assertEquals(1, StringUtilities.levenshteinDistance("naïve", "naive"));
        // Two accented characters each require a substitution, so distance is 2
        assertEquals(2, StringUtilities.levenshteinDistance("résumé", "resume"));
    }
}
