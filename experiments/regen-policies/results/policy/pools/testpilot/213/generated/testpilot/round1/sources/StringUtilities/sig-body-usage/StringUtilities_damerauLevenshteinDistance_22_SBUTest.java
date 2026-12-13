package com.cedarsoftware.util;

import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringUtilities_damerauLevenshteinDistance_22_SBUTest {

    @Test
    public void testDamerauLevenshteinDistance() {
        // null handling
        assertEquals("Both null should be distance 0", 0,
                StringUtilities.damerauLevenshteinDistance(null, null));
        assertEquals("Null source should return length of target", 5,
                StringUtilities.damerauLevenshteinDistance(null, "hello"));
        assertEquals("Null target should return length of source", 4,
                StringUtilities.damerauLevenshteinDistance("test", null));

        // empty handling
        assertEquals("Both empty strings", 0,
                StringUtilities.damerauLevenshteinDistance("", ""));
        assertEquals("Empty source", 3,
                StringUtilities.damerauLevenshteinDistance("", "abc"));
        assertEquals("Empty target", 2,
                StringUtilities.damerauLevenshteinDistance("ab", ""));

        // simple transposition
        assertEquals("Simple transposition (ca -> ac)", 1,
                StringUtilities.damerauLevenshteinDistance("ca", "ac"));

        // example from documentation
        assertEquals("book -> back (doc example)", 2,
                StringUtilities.damerauLevenshteinDistance("book", "back"));

        // classic Levenshtein case (no transposition)
        assertEquals("kitten -> sitting (classic Levenshtein)", 3,
                StringUtilities.damerauLevenshteinDistance("kitten", "sitting"));

        // transposition inside longer string
        assertEquals("aab -> aba (transposition of last two chars)", 1,
                StringUtilities.damerauLevenshteinDistance("aab", "aba"));

        // combination of operations
        // "example" -> "samples"
        // Expected distance: 3 (e->s substitution, x->a substitution, insert p)
        assertEquals("example -> samples", 3,
                StringUtilities.damerauLevenshteinDistance("example", "samples"));
    }
}
