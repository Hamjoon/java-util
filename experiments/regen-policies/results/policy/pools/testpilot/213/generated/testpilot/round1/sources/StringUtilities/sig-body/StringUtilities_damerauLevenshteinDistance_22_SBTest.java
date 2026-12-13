package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // Null / empty handling
        assertEquals(0, StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.damerauLevenshteinDistance("hello", null));
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("", "cat"));
        assertEquals(4, StringUtilities.damerauLevenshteinDistance("test", ""));

        // Simple substitution / insertion / deletion (Levenshtein part)
        // "kitten" → "sitting" : 3 edits (k→s, e→i, insert g)
        assertEquals(3, StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // Transposition cases (Damerau extension)
        // "ca" ↔ "ac" : one transposition
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // "abcd" → "acbd" : swap 'b' and 'c'
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));

        // Combination of substitution and transposition
        // "example" → "exampel" : transposition of 'l' and 'e' at the end
        assertEquals(1, StringUtilities.damerauLevenshteinDistance("example", "exampel"));

        // No changes needed
        assertEquals(0, StringUtilities.damerauLevenshteinDistance("identical", "identical"));
    }
}
