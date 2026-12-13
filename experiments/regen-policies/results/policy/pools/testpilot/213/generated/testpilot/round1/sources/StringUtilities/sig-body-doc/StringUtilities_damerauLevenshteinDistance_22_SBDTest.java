package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBDTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // null handling
        assertEquals("Both null should be distance 0", 0,
                StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals("Null source should return target length", 5,
                StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals("Null target should return source length", 4,
                StringUtilities.damerauLevenshteinDistance("test", null));

        // empty handling
        assertEquals("Empty source vs non‑empty target", 3,
                StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals("Non‑empty source vs empty target", 3,
                StringUtilities.damerauLevenshteinDistance("abc", ""));
        assertEquals("Both empty strings", 0,
                StringUtilities.damerauLevenshteinDistance("", ""));

        // identical strings
        assertEquals("Identical strings have distance 0", 0,
                StringUtilities.damerauLevenshteinDistance("same", "same"));

        // simple substitution (Levenshtein distance example)
        assertEquals("kitten → sitting distance should be 3", 3,
                StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // transposition cases – should count as a single edit
        assertEquals("Adjacent transposition \"ca\" → \"ac\" distance 1", 1,
                StringUtilities.damerauLevenshteinDistance("ca", "ac"));
        assertEquals("Adjacent transposition \"abcd\" → \"acbd\" distance 1", 1,
                StringUtilities.damerauLevenshteinDistance("abcd", "acbd"));
        assertEquals("Simple swap \"ab\" → \"ba\" distance 1", 1,
                StringUtilities.damerauLevenshteinDistance("ab", "ba"));

        // non‑adjacent transposition should not be counted as a single edit
        assertEquals("Non‑adjacent swap requires two edits", 2,
                StringUtilities.damerauLevenshteinDistance("abcdef", "abcfde"));
    }
}
